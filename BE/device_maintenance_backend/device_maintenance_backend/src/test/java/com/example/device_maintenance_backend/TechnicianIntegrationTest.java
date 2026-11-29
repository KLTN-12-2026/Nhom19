package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class TechnicianIntegrationTest {
    private static final String PATH="/api/v1/technicians";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenService tokens;
    private String admin,tech,otherTech,user;

    @BeforeEach void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,phone,full_name,role_id,active,available,token_version) values "
                + "(101,'user','unused','user@example.com',null,'User',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com',null,'Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','0901234567','Repair Specialist',3,true,true,0),"
                + "(105,'other-tech','unused','other@example.com',null,'Other Technician',3,true,false,0),"
                + "(106,'locked-tech','unused','locked@example.com',null,'Locked Technician',3,false,true,0),"
                + "(107,'deleted-tech','unused','deleted@example.com',null,'Deleted Technician',3,true,true,0),"
                + "(108,'empty-tech','unused','empty@example.com',null,'No Tasks',3,true,true,0)");
        jdbc.update("update `user` set deleted_at=CURRENT_TIMESTAMP where user_id=107");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true),(51,'Printers',true),(52,'Inactive',false)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values (500,'PC-500','Computer',50,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        jdbc.update("insert into technician_specializations (technician_id,category_id) values (103,50),(103,52),(105,51)");
        admin=token(102,2); tech=token(103,3); otherTech=token(105,3); user=token(101,1);
    }
    private String token(long id,long role) { return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@example.com",null,"Account",role)); }

    @Test void listAndAvailableFiltersUseRoleAccountStatusAndSpecializations() throws Exception {
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4)).andExpect(jsonPath("$.data[0].userId").value(103))
                .andExpect(jsonPath("$.data[0].password").doesNotHaveJsonPath());
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param("active","false"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.data[0].userId").value(106));
        mvc.perform(get(PATH+"/available").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
        mvc.perform(get(PATH+"/available").header(HttpHeaders.AUTHORIZATION,admin).param("categoryId","50"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.data[0].userId").value(103));
        mvc.perform(get(PATH+"/available").header(HttpHeaders.AUTHORIZATION,admin).param("categoryId","52"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        for(String search:List.of(" REPAIR ","tech@example.com","1234567")) {
            mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param("search",search))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        }
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param("search","%"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param("page","1").param("size","2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test void technicianCanSeeOwnProfileButCannotReadOtherTechnicians() throws Exception {
        mvc.perform(get(PATH+"/103").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.specializations.length()").value(2))
                .andExpect(jsonPath("$.data.specializations[0].categoryId").value(50));
        for(String suffix:List.of("","/workload","/tasks","/performance")) {
            mvc.perform(get(PATH+"/105"+suffix).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isForbidden());
        }
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isForbidden());
        mvc.perform(get(PATH+"/available").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isForbidden());
    }

    @Test void adminReplacesAndClearsSpecializationsWithoutDuplicateLinks() throws Exception {
        mvc.perform(put(PATH+"/103/specializations").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryIds\":[51,50]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.specializations.length()").value(2))
                .andExpect(jsonPath("$.data.specializations[0].categoryId").value(50));
        mvc.perform(get(PATH+"/103").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(put(PATH+"/103/specializations").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryIds\":[50]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.specializations.length()").value(1));
        assertThat(jdbc.queryForObject("select count(*) from technician_specializations where technician_id=103",Long.class)).isEqualTo(1);
        mvc.perform(put(PATH+"/103/specializations").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryIds\":[]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.specializations").isEmpty());
        assertThat(jdbc.queryForObject("select count(*) from technician_specializations where technician_id=103",Long.class)).isZero();
    }

    @ParameterizedTest @ValueSource(strings={"{}","{\"categoryIds\":null}","{\"categoryIds\":[null]}","{\"categoryIds\":[0]}",
            "{\"categoryIds\":[50,50]}","{\"categoryIds\":[50,999]}","{\"categoryIds\":[52]}"})
    void invalidSpecializationsLeaveExistingRowsUnchanged(String input) throws Exception {
        mvc.perform(put(PATH+"/103/specializations").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(input)).andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("select count(*) from technician_specializations where technician_id=103",Long.class)).isEqualTo(2);
    }

    @Test void availabilityControlsNewAssignmentWithoutInvalidatingTokenOrStoppingAssignedWork() throws Exception {
        mvc.perform(patch(PATH+"/103/availability").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\":false}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.available").value(false));
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk());
        String response=mvc.perform(post("/api/v1/maintenance-requests").header(HttpHeaders.AUTHORIZATION,user)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentId\":500,\"title\":\"Issue\",\"description\":\"Details\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id=((Number)JsonPath.read(response,"$.data.id")).longValue();
        mvc.perform(post("/api/v1/maintenance-requests/"+id+"/escalate").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/maintenance-requests/"+id+"/assign").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":103}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch(PATH+"/103/availability").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\":true}")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/maintenance-requests/"+id+"/assign").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":103}"))
                .andExpect(status().isOk());
        mvc.perform(patch(PATH+"/103/availability").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\":false}")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/maintenance-requests/"+id+"/accept").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk());
    }

    @Test void availabilityRejectsLockedAccountsAndChangesToOtherTechnicians() throws Exception {
        mvc.perform(patch(PATH+"/106/availability").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\":true}")).andExpect(status().isConflict());
        mvc.perform(patch(PATH+"/105/availability").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\":true}")).andExpect(status().isForbidden());
        mvc.perform(patch(PATH+"/103/availability").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{}")).andExpect(status().isBadRequest());
    }

    private void task(long id,long technician,String status,String created,String started,String resolved) {
        jdbc.update("insert into maintenance_requests (id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at,started_at,resolved_at) "
                        + "values (?,500,101,?,'CORRECTIVE',?,'Repair details',?,?,?,?)",id,technician,
                id==701 ? "Issue_%" : "Issue "+id,status,LocalDateTime.parse(created),
                started==null ? null : LocalDateTime.parse(started),resolved==null ? null : LocalDateTime.parse(resolved));
    }
    private void seedTasks() {
        String january="2026-01-01T00:00:00";
        task(700,103,"ASSIGNED",january,null,null);
        task(701,103,"IN_PROGRESS",january,null,null);
        task(702,103,"ON_HOLD",january,null,null);
        task(703,103,"RESOLVED",january,"2026-01-01T10:00:00","2026-01-01T11:00:00");
        task(704,103,"COMPLETED",january,"2026-01-01T12:00:00","2026-01-01T14:00:00");
        task(705,103,"CANCELLED",january,null,null);
        task(706,103,"REOPENED",january,null,null);
        task(707,103,"COMPLETED","2026-01-02T00:00:00","2026-01-01T14:00:00","2026-01-01T12:00:00");
        task(708,105,"COMPLETED",january,"2026-01-01T10:00:00","2026-01-01T11:00:00");
        task(709,103,"COMPLETED","2025-12-01T00:00:00","2025-12-01T10:00:00","2025-12-01T12:30:00");
        jdbc.update("insert into maintenance_status_history (request_id,changed_by,new_status,created_at) values "
                + "(706,101,'REOPENED',CURRENT_TIMESTAMP),(706,101,'REOPENED',CURRENT_TIMESTAMP)");
    }

    @Test void workloadCountsCurrentAssignmentsAndStatusBreakdown() throws Exception {
        seedTasks();
        mvc.perform(get(PATH+"/103/workload").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalTasks").value(9)).andExpect(jsonPath("$.data.openTasks").value(5))
                .andExpect(jsonPath("$.data.awaitingAcceptance").value(2)).andExpect(jsonPath("$.data.inProgress").value(1))
                .andExpect(jsonPath("$.data.onHold").value(1)).andExpect(jsonPath("$.data.awaitingConfirmation").value(1))
                .andExpect(jsonPath("$.data.completedTasks").value(3)).andExpect(jsonPath("$.data.byStatus.CANCELLED").value(1));
        mvc.perform(get(PATH+"/103").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.data.openTasks").value(5));
    }

    @Test void tasksSupportStatusSearchDateAndPaginationFilters() throws Exception {
        seedTasks();
        mvc.perform(get(PATH+"/103/tasks").header(HttpHeaders.AUTHORIZATION,tech).param("status","IN_PROGRESS")
                        .param("requestType","CORRECTIVE").param("equipmentId","500"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.data[0].id").value(701));
        mvc.perform(get(PATH+"/103/tasks").header(HttpHeaders.AUTHORIZATION,admin).param("search","%"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get(PATH+"/103/tasks").header(HttpHeaders.AUTHORIZATION,tech).param("size","2").param("page","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(9)).andExpect(jsonPath("$.totalPages").value(5));
        mvc.perform(get(PATH+"/103/tasks").header(HttpHeaders.AUTHORIZATION,tech)
                        .param("from","2026-01-01T00:00:00Z").param("to","2026-01-02T00:00:00Z"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(7));
        mvc.perform(get(PATH+"/105/tasks").header(HttpHeaders.AUTHORIZATION,otherTech))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
    }

    @Test void performanceUsesUtcCohortCountsReopensOnceAndIgnoresInvalidDurations() throws Exception {
        seedTasks();
        mvc.perform(get(PATH+"/103/performance").header(HttpHeaders.AUTHORIZATION,tech))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalTasks").value(9))
                .andExpect(jsonPath("$.data.completedTasks").value(3)).andExpect(jsonPath("$.data.reopenedRequests").value(1))
                .andExpect(jsonPath("$.data.timedRepairs").value(3)).andExpect(jsonPath("$.data.averageRepairSeconds").value(6600.0));
        mvc.perform(get(PATH+"/103/performance").header(HttpHeaders.AUTHORIZATION,admin)
                        .param("from","2026-01-01T00:00:00Z").param("to","2026-02-01T00:00:00Z"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalTasks").value(8))
                .andExpect(jsonPath("$.data.completedTasks").value(2)).andExpect(jsonPath("$.data.completionRatePercent").value(25.0))
                .andExpect(jsonPath("$.data.timedRepairs").value(2)).andExpect(jsonPath("$.data.averageRepairSeconds").value(5400.0));
        mvc.perform(get(PATH+"/103/performance").header(HttpHeaders.AUTHORIZATION,tech)
                        .param("from","2026-01-01T00:00:00Z").param("to","2026-01-02T00:00:00Z"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalTasks").value(7));
    }

    @Test void emptyWorkloadAndPerformanceReturnZeroWithoutInventingAnAverage() throws Exception {
        mvc.perform(get(PATH+"/108/workload").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.openTasks").value(0));
        mvc.perform(get(PATH+"/108/performance").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totalTasks").value(0))
                .andExpect(jsonPath("$.data.timedRepairs").value(0)).andExpect(jsonPath("$.data.averageRepairSeconds").doesNotExist());
    }

    @ParameterizedTest @ValueSource(longs={101,102,107,999})
    void nonTechnicianDeletedAndUnknownTargetsReturn404(long id) throws Exception {
        mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(patch(PATH+"/"+id+"/availability").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\":true}")).andExpect(status().isNotFound());
    }

    @ParameterizedTest @ValueSource(strings={"page=-1","size=0","size=101","categoryId=-1","active=invalid"})
    void invalidListFiltersReturn400(String input) throws Exception {
        String[] parts=input.split("=");
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param(parts[0],parts[1])).andExpect(status().isBadRequest());
    }

    @Test void invalidDateRangesAndIdsReturn400() throws Exception {
        mvc.perform(get(PATH+"/0").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
        for(String suffix:List.of("/tasks","/performance")) {
            mvc.perform(get(PATH+"/103"+suffix).header(HttpHeaders.AUTHORIZATION,admin)
                            .param("from","2026-02-01T00:00:00Z").param("to","2026-01-01T00:00:00Z"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test void roleRestrictionsAndAuthenticationApplyToAllEightApis() throws Exception {
        for(String suffix:List.of("","/available","/103","/103/workload","/103/tasks","/103/performance")) {
            mvc.perform(get(PATH+suffix).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
            mvc.perform(get(PATH+suffix)).andExpect(status().isUnauthorized());
        }
        mvc.perform(put(PATH+"/103/specializations").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryIds\":[50]}"))
                .andExpect(status().isForbidden());
        mvc.perform(put(PATH+"/103/specializations")).andExpect(status().isUnauthorized());
        mvc.perform(patch(PATH+"/103/availability")).andExpect(status().isUnauthorized());
        mvc.perform(patch(PATH+"/103/availability").header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"available\":true}"))
                .andExpect(status().isForbidden());
    }
}
