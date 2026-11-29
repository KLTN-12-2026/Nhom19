package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import com.example.device_maintenance_backend.service.DeviceService;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import com.jayway.jsonpath.JsonPath;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DeviceApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenService tokens;
    @Autowired DeviceService devices;
    private String admin;
    private String user;

    @BeforeEach
    void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(100,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(101,'user','unused','user@example.com','User',1,true,false,0),"
                + "(102,'tech','unused','tech@example.com','Technician',3,true,true,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true),(51,'Inactive',false)");
        jdbc.update("insert into equipment (id,code,name,category_id,technician_id,status) values "
                + "(500,'PC-500','Existing PC',50,102,'ACTIVE'),(501,'PC-501','Other PC',50,null,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        admin = "Bearer " + tokens.issue(new UserResponseDTO(100L,"admin","admin@example.com",null,"Admin",2L));
        user = "Bearer " + tokens.issue(new UserResponseDTO(101L,"user","user@example.com",null,"User",1L));
    }

    @Test void onlyOwnerCanLookupViewDocumentsAndRequestRepair() throws Exception {
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values (104,'resident-b','unused','b@example.com','Resident B',1,true,false,0)");
        jdbc.update("update equipment set owner_id=104 where id=501");
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.data[0].ownerId").value(101));
        for(String path:List.of("/api/v1/devices/501","/api/v1/devices/501/documents","/api/v1/devices/501/documents/1/download","/api/v1/equipment/code/PC-501","/api/v1/devices/code/PC-501")) {
            mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        }
        mvc.perform(get("/api/v1/equipment/code").param("code","PC-501").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/maintenance-requests").header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":501,\"ownerId\":101,\"title\":\"Spoof owner\",\"description\":\"Cannot request another apartment\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/maintenance-requests").header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":500,\"title\":\"My appliance\",\"description\":\"No power\"}"))
                .andExpect(status().isCreated());
        jdbc.update("update equipment set owner_id=null where id=501");
        mvc.perform(get("/api/v1/devices/501").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/devices/501").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
    }

    @Test void administratorCanTransferOwnershipAndOldOwnerCannotCreateNewRequests() throws Exception {
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values (104,'resident-b','unused','b@example.com','Resident B',1,true,false,0)");
        mvc.perform(put("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Apartment AC\",\"categoryId\":50,\"technicianId\":102,\"ownerId\":104}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.ownerFullName").value("Resident B"));
        mvc.perform(post("/api/v1/maintenance-requests").header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":500,\"title\":\"Old owner request\",\"description\":\"Must fail\"}"))
                .andExpect(status().isForbidden());
        String newOwner="Bearer "+tokens.issue(new UserResponseDTO(104L,"resident-b","b@example.com",null,"Resident B",1L));
        mvc.perform(get("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,newOwner)).andExpect(status().isOk());
        mvc.perform(post("/api/v1/maintenance-requests").header(HttpHeaders.AUTHORIZATION,newOwner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":500,\"title\":\"My AC\",\"description\":\"No cooling\"}"))
                .andExpect(status().isCreated());
    }

    @Test void ownerMustBeAnActiveResidentAndCannotBeOmitted() throws Exception {
        String body=createBody("OWNER-CHECK",50,null);
        for(String owner:List.of("100","102","999","null")) {
            mvc.perform(post("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                    .content(body.replace("\"ownerId\":101","\"ownerId\":"+owner))).andExpect(status().isBadRequest());
        }
        jdbc.update("update `user` set active=false where user_id=101");
        mvc.perform(post("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
    }

    private String createBody(String code, long category, Long technician) {
        return """
                {"code":"%s","name":"New PC","description":"Workstation","location":"Floor 3",
                 "ownerId":101,"categoryId":%d,"technicianId":%s}
                """.formatted(code, category, technician);
    }

    @Test
    void adminCreatesAndUpdatesDeviceWithImmutableCode() throws Exception {
        String body = mvc.perform(post("/api/v1/devices").header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content(createBody("NEW-001",50,102L)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.code").value("NEW-001"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andReturn().getResponse().getContentAsString();
        long id = ((Number)JsonPath.read(body,"$.data.id")).longValue();
        mvc.perform(put("/api/v1/devices/" + id).header(HttpHeaders.AUTHORIZATION, admin)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"name":"Updated PC","description":"Updated","location":"Floor 4","ownerId":101,"categoryId":50,"technicianId":null}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Updated PC"))
                .andExpect(jsonPath("$.data.code").value("NEW-001"));
        // DTO conversion must work after the service transaction has ended (open-in-view is disabled).
        assertThat(devices.detail(id).categoryName()).isEqualTo("Computers");
        mvc.perform(get("/api/v1/devices/" + id).header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.location").value("Floor 4"));
    }

    @Test
    void invalidCategoryTechnicianAndDuplicateCodeAreRejected() throws Exception {
        mvc.perform(post("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content(createBody("PC-500",50,null)))
                .andExpect(status().isConflict());
        for (String body : List.of(createBody("NEW",999,null), createBody("NEW",51,null),
                createBody("NEW",50,101L), createBody("NEW",50,999L), createBody(" ",50,null))) {
            mvc.perform(post("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin)
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        jdbc.update("update `user` set active=false where user_id=102");
        mvc.perform(post("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content(createBody("NEW",50,102L)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void statusIsValidatedAndCanBeUsedAsListFilter() throws Exception {
        mvc.perform(patch("/api/v1/devices/500/status").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"UNDER_MAINTENANCE\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("UNDER_MAINTENANCE"));
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,user).param("status","UNDER_MAINTENANCE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data[0].id").value(500));
        for (String body : List.of("{}","{\"status\":\"INVALID\"}")) {
            mvc.perform(patch("/api/v1/devices/500/status").header(HttpHeaders.AUTHORIZATION,admin)
                            .contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        }
    }

    private void seedHistory() {
        jdbc.update("insert into maintenance_requests (id,equipment_id,technician_id,request_type,title,description,status,created_at,resolution) values "
                + "(700,500,102,'CORRECTIVE','Older repair','Older issue','COMPLETED',TIMESTAMP '2026-01-01 00:00:00','Replaced part'),"
                + "(701,500,102,'CORRECTIVE','New repair','New issue','RESOLVED',TIMESTAMP '2026-02-01 00:00:00','Fixed'),"
                + "(702,501,102,'CORRECTIVE','Other device','Other issue','PENDING',TIMESTAMP '2026-03-01 00:00:00',null)");
    }

    @Test
    void historyIsPaginatedAndScopedToDevice() throws Exception {
        seedHistory();
        mvc.perform(get("/api/v1/devices/500/maintenance-history").header(HttpHeaders.AUTHORIZATION,admin).param("size","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.totalPages").value(2)).andExpect(jsonPath("$.data[0].id").value(701))
                .andExpect(jsonPath("$.data[0].resolution").value("Fixed"));
        mvc.perform(get("/api/v1/devices/500/maintenance-history").header(HttpHeaders.AUTHORIZATION,admin).param("page","1").param("size","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(700));
        mvc.perform(get("/api/v1/devices/999/maintenance-history").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/devices/500/maintenance-history").header(HttpHeaders.AUTHORIZATION,admin).param("size","101"))
                .andExpect(status().isBadRequest());
    }

    private long uploadDocument() throws Exception {
        var file = new MockMultipartFile("file","manual.pdf","application/pdf","%PDF-1.7 manual".getBytes(StandardCharsets.UTF_8));
        String response = mvc.perform(multipart("/api/v1/devices/500/documents").file(file).header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.uploadedBy").value(100))
                .andExpect(jsonPath("$.data.content").doesNotHaveJsonPath())
                .andReturn().getResponse().getContentAsString();
        return ((Number)JsonPath.read(response,"$.data.id")).longValue();
    }

    @Test
    void uploadListDownloadAndDeleteDocument() throws Exception {
        long id = uploadDocument();
        mvc.perform(get("/api/v1/devices/500/documents").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.data[0].fileName").value("manual.pdf"))
                .andExpect(jsonPath("$.data[0].content").doesNotHaveJsonPath());
        mvc.perform(get("/api/v1/devices/500/documents/"+id+"/download").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(content().bytes("%PDF-1.7 manual".getBytes(StandardCharsets.UTF_8)))
                .andExpect(header().string("X-Content-Type-Options","nosniff"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, org.hamcrest.Matchers.startsWith("attachment;")));
        mvc.perform(delete("/api/v1/devices/500/documents/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select count(*) from technical_documents",Long.class)).isZero();
        mvc.perform(get("/api/v1/devices/500/documents/"+id+"/download").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isNotFound());
    }

    @Test
    void documentsCannotBeReadOrDeletedThroughAnotherDevice() throws Exception {
        long id = uploadDocument();
        mvc.perform(get("/api/v1/devices/501/documents/"+id+"/download").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/devices/501/documents/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select count(*) from technical_documents",Long.class)).isEqualTo(1);
    }

    @Test
    void softDeletePreservesHistoryAndDocumentsButHidesDevice() throws Exception {
        seedHistory();
        long documentId = uploadDocument();
        mvc.perform(delete("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select count(*) from equipment where id=500 and deleted_at is not null",Long.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests where equipment_id=500",Long.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("select count(*) from technical_documents where equipment_id=500",Long.class)).isEqualTo(1);
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        for (String path : List.of("/500","/500/documents","/500/maintenance-history","/500/documents/"+documentId+"/download")) {
            mvc.perform(get("/api/v1/devices"+path).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        }
        mvc.perform(patch("/api/v1/devices/500/status").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ACTIVE\"}")).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"../manual.pdf","manual.exe","manual.html","bad\\manual.pdf"})
    void unsafeDocumentNamesAndTypesAreRejected(String name) throws Exception {
        mvc.perform(multipart("/api/v1/devices/500/documents")
                        .file(new MockMultipartFile("file",name,"application/octet-stream",new byte[]{1})).header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("select count(*) from technical_documents",Long.class)).isZero();
    }

    @Test
    void emptyMissingAndOversizedFilesAreRejected() throws Exception {
        mvc.perform(multipart("/api/v1/devices/500/documents").file(new MockMultipartFile("file","empty.pdf","application/pdf",new byte[0]))
                        .header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/v1/devices/500/documents").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/v1/devices/500/documents").file(new MockMultipartFile("file","large.pdf","application/pdf",new byte[10*1024*1024+1]))
                        .header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().is(413));
    }

    @Test
    void writesRequireAdminAndReadsRequireAuthentication() throws Exception {
        for (var request : List.of(post("/api/v1/devices"),put("/api/v1/devices/500"),
                patch("/api/v1/devices/500/status"),delete("/api/v1/devices/500"),delete("/api/v1/devices/500/documents/1"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
            mvc.perform(request.header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        }
        mvc.perform(multipart("/api/v1/devices/500/documents").file(new MockMultipartFile("file","manual.pdf","application/pdf",new byte[]{1}))
                        .header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        for (String path : List.of("/500","/500/maintenance-history","/500/documents","/500/documents/1/download")) {
            mvc.perform(get("/api/v1/devices"+path)).andExpect(status().isUnauthorized());
        }
    }
}
