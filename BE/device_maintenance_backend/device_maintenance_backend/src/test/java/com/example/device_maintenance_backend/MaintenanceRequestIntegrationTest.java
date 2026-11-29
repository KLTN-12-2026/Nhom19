package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MaintenanceRequestIntegrationTest {
    private static final String PATH="/api/v1/maintenance-requests";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenService tokens;
    private String user,otherUser,admin,tech,otherTech;

    @BeforeEach
    void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(101,'user','unused','user@example.com','User',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','Technician',3,true,true,0),"
                + "(104,'other','unused','other@example.com','Other User',1,true,false,0),"
                + "(105,'tech2','unused','tech2@example.com','Other Technician',3,true,true,0),"
                + "(106,'unavailable','unused','unavailable@example.com','Unavailable',3,true,false,0),"
                + "(107,'deleted','unused','deleted@example.com','Deleted',3,true,true,0)");
        jdbc.update("update `user` set deleted_at=CURRENT_TIMESTAMP where user_id=107");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values "
                + "(500,'PC-500','Computer',50,'ACTIVE'),(501,'PC-501','Retired',50,'RETIRED'),"
                + "(502,'PC-502','Deleted',50,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        jdbc.update("update equipment set deleted_at=CURRENT_TIMESTAMP where id=502");
        jdbc.update("insert into equipment (id,code,name,category_id,status,owner_id) values (503,'AC-503','Second resident appliance',50,'ACTIVE',104)");
        user=token(101,1); admin=token(102,2); tech=token(103,3); otherUser=token(104,1); otherTech=token(105,3);
    }

    @ParameterizedTest
    @ValueSource(strings={"LOW","HIGH","CRITICAL"})
    void userCannotChoosePriorityWhenCreatingRequest(String priority) throws Exception {
        mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":500,\"title\":\"Priority check\",\"description\":\"Device does not start\",\"priority\":\""+priority+"\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.priority").doesNotHaveJsonPath());
    }

    @Test void requestsAreOldestFirstWithStablePaginationForAllRoles() throws Exception {
        long first=create(user,"FIFO first"),second=create(user,"FIFO second"),oldest=create(user,"FIFO oldest");
        for(long id:List.of(first,second,oldest)){escalate(id);assign(id,103);}
        jdbc.update("update maintenance_requests set created_at=TIMESTAMP '2026-01-02 00:00:00' where id in (?,?)",first,second);
        jdbc.update("update maintenance_requests set created_at=TIMESTAMP '2026-01-01 00:00:00' where id=?",oldest);
        for(String authorization:List.of(user,admin,tech)) {
            mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,authorization).param("search","FIFO"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(oldest))
                    .andExpect(jsonPath("$.data[1].id").value(first)).andExpect(jsonPath("$.data[2].id").value(second))
                    .andExpect(jsonPath("$.data[0].priority").doesNotHaveJsonPath());
        }
        mvc.perform(get(PATH+"/my").header(HttpHeaders.AUTHORIZATION,tech).param("search","FIFO").param("size","1").param("page","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(first));
        mvc.perform(get("/api/v1/technicians/103/tasks").header(HttpHeaders.AUTHORIZATION,tech).param("search","FIFO"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(oldest));
        for(String authorization:List.of(user,admin,tech)) {
            mvc.perform(patch(PATH+"/"+first+"/priority").header(HttpHeaders.AUTHORIZATION,authorization)
                    .contentType(MediaType.APPLICATION_JSON).content("{\"priority\":\"CRITICAL\"}"))
                    .andExpect(status().is4xxClientError());
        }
    }

    @Test void onlyRequesterCanConfirmResidentRepairAfterTechnicianResolvesIt() throws Exception {
        long id=create(user,"Resident confirmation");
        action(id,"cancel",admin,null).andExpect(status().isForbidden());
        begin(id);resolve(id,tech).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("RESOLVED"));
        action(id,"confirm",admin,null).andExpect(status().isForbidden());
        action(id,"confirm",tech,null).andExpect(status().isForbidden());
        action(id,"confirm",otherUser,null).andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("select status from maintenance_requests where id=?",String.class,id)).isEqualTo("RESOLVED");
        action(id,"confirm",user,null).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.completedAt").isString());
    }

    private String token(long id,long role) {
        return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@example.com",null,"Account",role));
    }
    private long create(String authorization,String title) throws Exception {
        long equipment=authorization.equals(otherUser) ? 503 : 500;
        String body=mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,authorization).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\":"+equipment+",\"title\":\""+title+"\",\"description\":\"Computer does not start\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.status").value("CREATED"))
                .andExpect(jsonPath("$.data.requestType").value("CORRECTIVE"))
                .andExpect(jsonPath("$.data.priority").doesNotHaveJsonPath())
                .andReturn().getResponse().getContentAsString();
        return ((Number)JsonPath.read(body,"$.data.id")).longValue();
    }
    private ResultActions action(long id,String action,String authorization,String body) throws Exception {
        var request=post(PATH+"/"+id+"/"+action).header(HttpHeaders.AUTHORIZATION,authorization);
        if (body!=null) request.contentType(MediaType.APPLICATION_JSON).content(body);
        return mvc.perform(request);
    }
    private void escalate(long id) throws Exception { action(id,"escalate",user,null).andExpect(status().isOk()); }
    private void assign(long id,long technician) throws Exception {
        action(id,"assign",admin,"{\"technicianId\":"+technician+"}").andExpect(status().isOk());
    }
    private void progress(long id,String next,String authorization) throws Exception {
        mvc.perform(patch(PATH+"/"+id+"/status").header(HttpHeaders.AUTHORIZATION,authorization).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\""+next+"\"}")).andExpect(status().isOk());
    }
    private void begin(long id) throws Exception {
        escalate(id); assign(id,103); action(id,"accept",tech,null).andExpect(status().isOk()); progress(id,"IN_PROGRESS",tech);
    }
    private ResultActions resolve(long id,String authorization) throws Exception {
        return action(id,"resolve",authorization,"{\"actualCause\":\"Power supply failed\",\"resolution\":\"Replaced supply\"}");
    }

    @Test
    void fullRepairWorkflowUpdatesTimestampsVersionAndTimeline() throws Exception {
        long id=create(user,"Power failure");
        mvc.perform(put(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated failure\",\"description\":\"Detailed report\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.requesterId").value(101));
        escalate(id); assign(id,103);
        action(id,"accept",tech,null).andExpect(status().isOk()).andExpect(jsonPath("$.data.acceptedAt").isString());
        progress(id,"IN_PROGRESS",tech); progress(id,"ON_HOLD",tech); progress(id,"IN_PROGRESS",tech);
        resolve(id,tech).andExpect(status().isOk()).andExpect(jsonPath("$.data.resolvedAt").isString())
                .andExpect(jsonPath("$.data.actualCause").value("Power supply failed"));
        action(id,"confirm",user,null).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED"))
                .andExpect(jsonPath("$.data.completedAt").isString());
        for(String authorization:List.of(user,admin,tech,otherUser)) {
            action(id,"reopen",authorization,"{\"note\":\"Must remain completed\"}").andExpect(status().is4xxClientError());
        }
        mvc.perform(get(PATH+"/"+id+"/timeline").header(HttpHeaders.AUTHORIZATION,user).param("size","100"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(10))
                .andExpect(jsonPath("$.data[0].newStatus").value("CREATED"))
                .andExpect(jsonPath("$.data[9].newStatus").value("COMPLETED"));
        assertThat(jdbc.queryForObject("select version from maintenance_requests where id=?",Long.class,id)).isGreaterThan(0);
        action(id,"accept",tech,null).andExpect(status().isConflict());
    }

    @Test void requesterCanRejectResolutionBeforeConfirmingCompletion() throws Exception {
        long id=create(user,"Still faulty");begin(id);resolve(id,tech).andExpect(status().isOk());
        action(id,"reopen",user,"{\"note\":\"Still faulty on inspection\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REOPENED"));
        action(id,"accept",tech,null).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ACCEPTED"));
    }

    @Test
    void unassignedPendingRequestCanBeAcceptedByOneTechnician() throws Exception {
        long id=create(user,"Unassigned failure");
        action(id,"accept",tech,null).andExpect(status().isForbidden());
        escalate(id);
        action(id,"accept",tech,null).andExpect(status().isOk()).andExpect(jsonPath("$.data.technicianId").value(103));
        action(id,"accept",otherTech,null).andExpect(status().isForbidden());
        action(id,"accept",tech,null).andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select technician_id from maintenance_requests where id=?",Long.class,id)).isEqualTo(103);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=?",Long.class,id)).isEqualTo(3);
    }

    @Test
    void adminCanReassignAndOldTechnicianLosesAccess() throws Exception {
        long id=create(user,"Reassignment"); begin(id);
        action(id,"reassign",admin,"{\"technicianId\":105,\"note\":\"Shift change\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.data.technicianId").value(105));
        mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isForbidden());
        action(id,"accept",otherTech,null).andExpect(status().isOk());
        action(id,"reassign",admin,"{\"technicianId\":105}").andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=? and old_technician_id=103 and new_technician_id=105",Long.class,id))
                .isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(longs={101,106,107,999})
    void assignmentRejectsNonTechnicianUnavailableDeletedAndMissingAccounts(long technicianId) throws Exception {
        long id=create(user,"Assignment validation"); escalate(id);
        action(id,"assign",admin,"{\"technicianId\":"+technicianId+"}").andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("select technician_id from maintenance_requests where id=?",Long.class,id)).isNull();
    }

    @Test
    void selfResolutionAndCancellationAreTerminal() throws Exception {
        long self=create(user,"Self repaired");
        action(self,"self-resolve",user,"{\"note\":\"Reconnected cable\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SELF_RESOLVED"));
        action(self,"escalate",user,null).andExpect(status().isConflict());
        long cancelled=create(user,"Cancelled repair");
        action(cancelled,"cancel",user,null).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("CANCELLED"));
        action(cancelled,"escalate",user,null).andExpect(status().isConflict());
    }

    @Test
    void illegalTransitionsCannotSkipAcceptanceOrResolution() throws Exception {
        long id=create(user,"State validation");
        action(id,"confirm",user,null).andExpect(status().isConflict());
        action(id,"reopen",user,null).andExpect(status().isConflict());
        action(id,"assign",admin,"{\"technicianId\":103}").andExpect(status().isConflict());
        escalate(id); assign(id,103);
        mvc.perform(patch(PATH+"/"+id+"/status").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}")).andExpect(status().isConflict());
        action(id,"accept",tech,null).andExpect(status().isOk());
        resolve(id,tech).andExpect(status().isConflict());
        mvc.perform(patch(PATH+"/"+id+"/status").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}")).andExpect(status().isConflict());
        progress(id,"IN_PROGRESS",tech);
        action(id,"cancel",user,null).andExpect(status().isConflict());
        action(id,"cancel",admin,"{\"note\":\"Equipment replaced\"}").andExpect(status().isForbidden());
    }

    @Test
    void anotherUserCannotReadOrMutateRequests() throws Exception {
        long id=create(user,"Private request");
        for(String suffix:List.of("","/timeline","/attachments")) {
            mvc.perform(get(PATH+"/"+id+suffix).header(HttpHeaders.AUTHORIZATION,otherUser)).andExpect(status().isForbidden());
        }
        for(String name:List.of("self-resolve","escalate","confirm","reopen","cancel")) {
            action(id,name,otherUser,null).andExpect(status().isForbidden());
        }
        mvc.perform(put(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,otherUser).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Unauthorized\",\"description\":\"Unauthorized\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotBypassRequestOwnershipThroughEquipmentHistory() throws Exception {
        create(otherUser,"Private other user issue");
        mvc.perform(get("/api/v1/devices/500/maintenance-history").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/devices/500/maintenance-history").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk());
    }

    @Test
    void listAndMyRequestsApplyOwnershipAndAssignmentFilters() throws Exception {
        long pending=create(user,"Pending own"); escalate(pending);
        long assigned=create(user,"Assigned own"); escalate(assigned); assign(assigned,105);
        create(otherUser,"Private other");
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(3));
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("requesterId","104"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,otherTech)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
        mvc.perform(get(PATH+"/my").header(HttpHeaders.AUTHORIZATION,otherTech)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get(PATH+"/my").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        mvc.perform(get(PATH+"/my").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
        mvc.perform(get(PATH+"/my").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isForbidden());
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("status","PENDING").param("equipmentId","500").param("requestType","CORRECTIVE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchEscapesWildcardsAndPaginates() throws Exception {
        create(user,"100% test_case"); create(user,"Ordinary issue");
        for(String term:List.of("%","_","TEST_CASE")) {
            mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("search",term))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        }
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("size","1").param("page","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.totalPages").value(2));
    }

    @ParameterizedTest
    @CsvSource({"POST,assign,USER","POST,reassign,USER","PATCH,status,ADMIN",
            "POST,accept,USER","POST,resolve,ADMIN","POST,confirm,TECHNICIAN","POST,reopen,ADMIN","POST,cancel,TECHNICIAN"})
    void actionsRejectWrongRoles(String method,String operation,String role) throws Exception {
        long id=create(user,"Role test");
        String authorization=switch(role) { case "ADMIN" -> admin; case "TECHNICIAN" -> tech; default -> user; };
        String body="{\"technicianId\":103,\"priority\":\"HIGH\",\"status\":\"IN_PROGRESS\",\"actualCause\":\"Cause\",\"resolution\":\"Fix\"}";
        var request=method.equals("PATCH") ? patch(PATH+"/"+id+"/"+operation) : post(PATH+"/"+id+"/"+operation);
        mvc.perform(request.header(HttpHeaders.AUTHORIZATION,authorization).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void createIsUserOnlyAndRequiresUsableEquipment() throws Exception {
        for(String authorization:List.of(admin,tech)) {
            mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,authorization).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"equipmentId\":500,\"title\":\"Issue\",\"description\":\"Issue details\"}"))
                    .andExpect(status().isForbidden());
        }
        for(long equipmentId:List.of(502L,999L)) {
            mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"equipmentId\":"+equipmentId+",\"title\":\"Issue\",\"description\":\"Details\"}"))
                    .andExpect(status().isNotFound());
        }
        mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"equipmentId\":501,\"title\":\"Issue\",\"description\":\"Details\"}"))
                .andExpect(status().isConflict());
    }

    @ParameterizedTest
    @ValueSource(strings={"{}","{\"equipmentId\":0,\"title\":\"Issue\",\"description\":\"Details\"}",
            "{\"equipmentId\":500,\"title\":\" \",\"description\":\"Details\"}",
            "{\"equipmentId\":500,\"title\":\"Issue\",\"description\":\" \"}"})
    void invalidCreateBodiesReturn400(String body) throws Exception {
        mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidActionBodiesAndMissingRequestsReturnExpectedErrors() throws Exception {
        long id=create(user,"Validation");
        action(id,"assign",admin,"{}").andExpect(status().isBadRequest());

        begin(id);
        action(id,"resolve",tech,"{\"actualCause\":\" \",\"resolution\":\"Fix\"}").andExpect(status().isBadRequest());
        mvc.perform(get(PATH+"/999").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(get(PATH+"/0").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings={"page=-1","size=0","size=101","status=INVALID","equipmentId=-1"})
    void invalidListFiltersReturn400(String parameter) throws Exception {
        String[] parts=parameter.split("=");
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param(parts[0],parts[1])).andExpect(status().isBadRequest());
    }

    private long upload(long id,String authorization,String name,byte[] bytes) throws Exception {
        String response=mvc.perform(multipart(PATH+"/"+id+"/attachments")
                        .file(new MockMultipartFile("file",name,"application/octet-stream",bytes)).header(HttpHeaders.AUTHORIZATION,authorization))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.storageKey").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.data.content").doesNotHaveJsonPath()).andReturn().getResponse().getContentAsString();
        return ((Number)JsonPath.read(response,"$.data.id")).longValue();
    }

    @Test
    void attachmentsEnforceOwnershipRequestScopeAndSoftDeletion() throws Exception {
        long id=create(user,"Attachments");
        byte[] bytes="request photo".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        long attachment=upload(id,user,"photo.png",bytes);
        mvc.perform(get(PATH+"/"+id+"/attachments/"+attachment+"/download").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(content().bytes(bytes));
        mvc.perform(get(PATH+"/"+id+"/attachments/"+attachment+"/download").header(HttpHeaders.AUTHORIZATION,otherUser))
                .andExpect(status().isForbidden());
        long second=create(user,"Another request");
        mvc.perform(delete(PATH+"/"+second+"/attachments/"+attachment).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isNotFound());
        begin(id);
        long technical=upload(id,tech,"report.pdf",new byte[]{1,2,3});
        mvc.perform(delete(PATH+"/"+id+"/attachments/"+technical).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        mvc.perform(delete(PATH+"/"+id+"/attachments/"+attachment).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isForbidden());
        mvc.perform(delete(PATH+"/"+id+"/attachments/"+technical).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk());
        mvc.perform(get(PATH+"/"+id+"/attachments").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        assertThat(jdbc.queryForObject("select count(*) from maintenance_attachments where id=? and deleted_at is not null",Long.class,technical)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_attachment_contents where attachment_id=?",Long.class,technical)).isZero();
        resolve(id,tech).andExpect(status().isOk()); action(id,"confirm",user,null).andExpect(status().isOk());
        mvc.perform(delete(PATH+"/"+id+"/attachments/"+attachment).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isConflict());
        mvc.perform(delete(PATH+"/"+id+"/attachments/"+attachment).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(get(PATH+"/"+id+"/attachments/"+attachment+"/download").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isNotFound());
    }

    @Test
    void pendingTechniciansCanReadAttachmentsButOnlyAssignedTechnicianCanUpload() throws Exception {
        long id=create(user,"Pending attachments"); upload(id,user,"details.txt",new byte[]{1}); escalate(id);
        mvc.perform(get(PATH+"/"+id+"/attachments").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk());
        mvc.perform(multipart(PATH+"/"+id+"/attachments").file(new MockMultipartFile("file","details.txt","text/plain",new byte[]{1}))
                        .header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isForbidden());
        mvc.perform(multipart(PATH+"/"+id+"/attachments").file(new MockMultipartFile("file","details.txt","text/plain",new byte[]{1}))
                        .header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings={"../photo.png","folder\\photo.png","file.exe","file.html"})
    void unsafeAttachmentsAreRejected(String name) throws Exception {
        long id=create(user,"Unsafe attachment");
        mvc.perform(multipart(PATH+"/"+id+"/attachments").file(new MockMultipartFile("file",name,"application/octet-stream",new byte[]{1}))
                        .header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("select count(*) from maintenance_attachments",Long.class)).isZero();
    }

    @Test
    void emptyAndOversizedAttachmentsAreRejected() throws Exception {
        long id=create(user,"Size validation");
        mvc.perform(multipart(PATH+"/"+id+"/attachments").file(new MockMultipartFile("file","file.pdf","application/pdf",new byte[0]))
                        .header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isBadRequest());
        mvc.perform(multipart(PATH+"/"+id+"/attachments").file(new MockMultipartFile("file","file.pdf","application/pdf",new byte[10*1024*1024+1]))
                        .header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().is(413));
        mvc.perform(multipart(PATH+"/"+id+"/attachments").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isBadRequest());
    }

    @Test
    void allMaintenanceEndpointsRequireAuthentication() throws Exception {
        for(var request:List.of(get(PATH),get(PATH+"/my"),get(PATH+"/1"),post(PATH),put(PATH+"/1"),
                get(PATH+"/1/timeline"),get(PATH+"/1/attachments"),delete(PATH+"/1/attachments/1"),get(PATH+"/1/attachments/1/download"),
                patch(PATH+"/1/priority"),patch(PATH+"/1/status"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
        }
        for(String action:List.of("self-resolve","escalate","accept","assign","reassign","resolve","confirm","reopen","cancel")) {
            mvc.perform(post(PATH+"/1/"+action)).andExpect(status().isUnauthorized());
        }
    }
}
