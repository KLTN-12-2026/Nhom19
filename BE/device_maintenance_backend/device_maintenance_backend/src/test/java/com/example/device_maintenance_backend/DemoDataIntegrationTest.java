package com.example.device_maintenance_backend;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
public class DemoDataIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired DataSource dataSource;
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired jakarta.persistence.EntityManager entityManager;

    // H2 lacks MySQL's UTC_TIMESTAMP function; timestamps use the same UTC semantics as MySQL.
    public static LocalDateTime utcTimestamp(int precision) { return LocalDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MICROS); }
    @BeforeAll static void installUtcFunction(@Autowired JdbcTemplate jdbc) {
        jdbc.execute("CREATE ALIAS IF NOT EXISTS UTC_TIMESTAMP FOR 'com.example.device_maintenance_backend.DemoDataIntegrationTest.utcTimestamp'");
    }
    @BeforeEach void seed() throws Exception {
        jdbc.update("insert into role (role_id,description) values (1,'Existing User'),(2,'Existing Admin'),(3,'Existing Technician')");
        jdbc.update("insert into `user` (user_name,password,email,full_name,role_id,active,available,token_version) "
                + "values ('existing_account','unchanged-password','existing@example.com','Existing Person',1,true,false,4)");
        // H2 starts from current entity schema. Adapt the immutable legacy seed to that schema;
        // V18 itself is exercised separately by RemovePriorityMigrationTest.
        String legacy=new ClassPathResource("db/fixtures/screen_data.sql").getContentAsString(java.nio.charset.StandardCharsets.UTF_8)
                .replaceAll(",\\s*priority\\s*,",",").replaceAll(",\\s*'(LOW|MEDIUM|HIGH|CRITICAL)'","");
        var script=new ResourceDatabasePopulator(new org.springframework.core.io.ByteArrayResource(legacy.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        script.setSqlScriptEncoding("UTF-8");script.execute(dataSource);
        jdbc.update("update equipment set owner_id=(select user_id from `user` where user_name='nm_user')");
    }
    private long requestId(String title) { return jdbc.queryForObject("select id from maintenance_requests where title=?",Long.class,title); }
    private long equipmentId(String code) { return jdbc.queryForObject("select id from equipment where code=?",Long.class,code); }
    private String login(String username) throws Exception {
        var response=mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"identifier\":\""+username+"\",\"password\":\"NexMaint@123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer "+JsonPath.read(response,"$.data.accessToken");
    }

    @Test void seedPreservesExistingRowsAndContainsNoBrokenReferencesOrPlaceholderFiles() {
        assertThat(jdbc.queryForObject("select count(*) from role",Long.class)).isEqualTo(3);
        assertThat(jdbc.queryForObject("select description from role where role_id=2",String.class)).isEqualTo("Existing Admin");
        assertThat(jdbc.queryForMap("select full_name,password,token_version from `user` where user_name='existing_account'"))
                .containsEntry("full_name","Existing Person").containsEntry("password","unchanged-password").containsEntry("token_version",4L);
        assertThat(jdbc.queryForObject("select count(*) from `user`",Long.class)).isEqualTo(8);
        assertThat(jdbc.queryForObject("select count(*) from equipment",Long.class)).isEqualTo(12);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests",Long.class)).isEqualTo(16);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_schedules",Long.class)).isEqualTo(7);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_checklist_items",Long.class)).isEqualTo(11);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_feedback",Long.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_costs",Long.class)).isEqualTo(7);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_comments",Long.class)).isEqualTo(8);
        assertThat(jdbc.queryForObject("select count(*) from technical_documents where size_bytes<>octet_length(content)",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_attachments a join maintenance_attachment_contents c on c.attachment_id=a.id where a.size_bytes<>octet_length(c.content)",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests r left join equipment e on r.equipment_id=e.id where e.id is null",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_feedback f join maintenance_requests r on f.request_id=r.id where f.technician_id<>r.technician_id or f.user_id<>r.requester_id or r.status<>'COMPLETED'",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from equipment e join locations l on e.location_id=l.id where e.location<>l.name",Long.class)).isZero();
        for(String hash:jdbc.queryForList("select password from `user` where user_name like 'nm_%'",String.class)) {
            assertThat(passwordEncoder.matches("NexMaint@123",hash)).isTrue();
        }
    }

    @Test void seededAccountsCanAuthenticateAndReadScreensWithCorrectPermissions() throws Exception {
        String admin=login("nm_admin"),user=login("nm_user"),tech=login("nm_tech");
        mvc.perform(get("/api/v1/admin/users").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(8));
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(12));
        mvc.perform(get("/api/v1/categories").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(6));
        mvc.perform(get("/api/v1/locations").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(6));
        mvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.userName").value("nm_user"));
        mvc.perform(get("/api/v1/equipment/code").param("code","DEMO-PC-001").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("UNDER_MAINTENANCE"));
        mvc.perform(get("/api/v1/maintenance-requests/my").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(11));
        mvc.perform(get("/api/v1/maintenance-requests/my").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(9));
        mvc.perform(get("/api/v1/maintenance-schedules/upcoming").param("days","30").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total",greaterThanOrEqualTo(3)));
        mvc.perform(get("/api/v1/maintenance-schedules/overdue").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total",greaterThanOrEqualTo(2)));
        var now=java.time.Instant.now();
        mvc.perform(get("/api/v1/maintenance-schedules/calendar").param("from",now.minus(30,ChronoUnit.DAYS).toString()).param("to",now.plus(30,ChronoUnit.DAYS).toString()).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].scheduleId").exists());
        mvc.perform(get("/api/v1/admin/users").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"identifier\":\"nm_locked\",\"password\":\"NexMaint@123\"}")).andExpect(status().isUnauthorized());
    }

    @Test void realAttachmentsChecklistCostsFeedbackAndNotificationsAreVisibleThroughApis() throws Exception {
        String user=login("nm_user"),tech=login("nm_tech"),admin=login("nm_admin");
        long request=requestId("Máy tính không khởi động"),device=equipmentId("DEMO-PC-001");
        mvc.perform(get("/api/v1/maintenance-requests/"+request+"/timeline").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.total",greaterThanOrEqualTo(4)));
        mvc.perform(get("/api/v1/maintenance-requests/"+request+"/comments").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(4));
        mvc.perform(get("/api/v1/maintenance-requests/"+request+"/checklist").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(4)).andExpect(jsonPath("$.data.readyToResolve").value(false));
        mvc.perform(get("/api/v1/maintenance-requests/"+request+"/costs").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
        mvc.perform(get("/api/v1/equipment/"+device+"/cost-summary").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.data.totals.approvedTotal").value(850000));
        long attachment=jdbc.queryForObject("select id from maintenance_attachments where request_id=?",Long.class,request);
        byte[] attachmentBytes=jdbc.queryForObject("select content from maintenance_attachment_contents where attachment_id=?",byte[].class,attachment);
        mvc.perform(get("/api/v1/maintenance-requests/"+request+"/attachments/"+attachment+"/download").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(content().bytes(attachmentBytes));
        long document=jdbc.queryForObject("select id from technical_documents where equipment_id=?",Long.class,device);
        byte[] documentBytes=jdbc.queryForObject("select content from technical_documents where id=?",byte[].class,document);
        mvc.perform(get("/api/v1/devices/"+device+"/documents/"+document+"/download").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(content().bytes(documentBytes));
        mvc.perform(get("/api/v1/equipment/"+device+"/qr-code").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG));
        mvc.perform(get("/api/v1/maintenance-requests/"+requestId("Màn hình nhấp nháy")+"/feedback").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.rating").value(5));
        mvc.perform(get("/api/v1/notifications/unread-count").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.count").value(1));
    }

    @Test void apartmentSeedGivesEachResidentTheirOwnEquipment() throws Exception {
        // Unlike the legacy fixtures above, apartment migration supplies explicit owners.
        jdbc.update("update equipment set owner_id=null");
        entityManager.clear();
        var script=new ResourceDatabasePopulator(new ClassPathResource("db/fixtures/apartment_owned_equipment.sql"));
        script.setSqlScriptEncoding("UTF-8");script.execute(dataSource);
        String residentA=login("nm_user"),residentB=login("nm_user_ops");
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,residentA)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
        mvc.perform(get("/api/v1/equipment/code").param("code","APT-A101-AC").header(HttpHeaders.AUTHORIZATION,residentA))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Điều hòa phòng khách A101"));
        mvc.perform(get("/api/v1/equipment/code").param("code","APT-A101-AC").header(HttpHeaders.AUTHORIZATION,residentB)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,residentB)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
    }

    @Test void deviceDetailAndLookupReturnTechnicianNameForUsers() throws Exception {
        String user=login("nm_user");
        long device=equipmentId("DEMO-PC-001");
        jdbc.update("update `user` set full_name='Device Technician' where user_id=(select technician_id from equipment where id=?)",device);
        mvc.perform(get("/api/v1/devices/"+device).header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.technicianFullName").value("Device Technician"));
        mvc.perform(get("/api/v1/equipment/code").param("code","DEMO-PC-001").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.technicianFullName").value("Device Technician"));
        jdbc.update("update `user` set full_name='' where user_id=(select technician_id from equipment where id=?)",device);
        entityManager.clear();
        mvc.perform(get("/api/v1/devices/"+device).header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.technicianFullName").value("nm_tech"));
    }

    @Test void listDetailAndReassignmentReturnCurrentTechnicianFullName() throws Exception {
        String admin=login("nm_admin"),user=login("nm_user");
        long technician=jdbc.queryForObject("select user_id from `user` where user_name='nm_tech'",Long.class);
        long replacement=jdbc.queryForObject("select user_id from `user` where user_name='nm_tech_hvac'",Long.class);
        jdbc.update("update `user` set full_name='Assigned Technician' where user_id=?",technician);
        jdbc.update("update `user` set full_name='Replacement Technician' where user_id=?",replacement);
        jdbc.update("update `user` set full_name='Request Owner' where user_name='nm_user'");
        entityManager.clear();
        long id=jdbc.queryForObject("select min(id) from maintenance_requests where technician_id=? and status='ASSIGNED'",Long.class,technician);
        mvc.perform(get("/api/v1/maintenance-requests/"+id).header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.technicianFullName").value("Assigned Technician"))
                .andExpect(jsonPath("$.data.requesterFullName").value("Request Owner"));
        mvc.perform(get("/api/v1/maintenance-requests/my").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[?(@.id == "+id+")].technicianFullName",org.hamcrest.Matchers.hasItem("Assigned Technician")));
        mvc.perform(post("/api/v1/maintenance-requests/"+id+"/reassign").header(HttpHeaders.AUTHORIZATION,admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":"+replacement+"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.technicianFullName").value("Replacement Technician"));
        mvc.perform(get("/api/v1/maintenance-requests/"+id).header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.technicianFullName").value("Replacement Technician"));
    }

    @Test void userCanCreateRequestForDeviceFoundByQrCode() throws Exception {
        String user=login("nm_user");
        String lookup=mvc.perform(get("/api/v1/equipment/code").param("code","DEMO-NW-002").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.code").value("DEMO-NW-002"))
                .andReturn().getResponse().getContentAsString();
        long device=((Number)JsonPath.read(lookup,"$.data.id")).longValue();
        String created=mvc.perform(post("/api/v1/maintenance-requests").header(HttpHeaders.AUTHORIZATION,user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentId\":"+device+",\"title\":\"Router connection issue\",\"description\":\"Cannot access local network\",\"priority\":\"MEDIUM\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.equipmentId").value(device))
                .andExpect(jsonPath("$.data.status").value("CREATED")).andReturn().getResponse().getContentAsString();
        long id=((Number)JsonPath.read(created,"$.data.id")).longValue();
        mvc.perform(get("/api/v1/maintenance-requests/"+id).header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.equipmentCode").value("DEMO-NW-002"));
        assertThat(jdbc.queryForObject("select equipment_id from maintenance_requests where id=?",Long.class,id)).isEqualTo(device);
    }

    @Test void userAdminAndTechnicianCanCompleteANewRequestThroughAuthenticatedApis() throws Exception {
        String user=login("nm_user"),admin=login("nm_admin"),tech=login("nm_tech"),otherUser=login("nm_user_ops");
        long technician=jdbc.queryForObject("select user_id from `user` where user_name='nm_tech'",Long.class);
        String created=mvc.perform(post("/api/v1/maintenance-requests").header(HttpHeaders.AUTHORIZATION,user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"equipmentId\":"+equipmentId("DEMO-PR-001")+",\"title\":\"Workflow audit\",\"description\":\"Printer does not respond\",\"priority\":\"HIGH\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.status").value("CREATED")).andReturn().getResponse().getContentAsString();
        long id=((Number)JsonPath.read(created,"$.data.id")).longValue();String base="/api/v1/maintenance-requests/"+id;
        mvc.perform(get(base).header(HttpHeaders.AUTHORIZATION,otherUser)).andExpect(status().isForbidden());
        mvc.perform(post(base+"/escalate").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("PENDING"));
        mvc.perform(get("/api/v1/maintenance-requests").param("search","Workflow audit").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(id));
        String assignment="{\"technicianId\":"+technician+"}";
        mvc.perform(post(base+"/assign").header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON).content(assignment)).andExpect(status().isForbidden());
        mvc.perform(post(base+"/assign").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON).content(assignment))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ASSIGNED"));
        mvc.perform(get("/api/v1/maintenance-requests/my").param("search","Workflow audit").header(HttpHeaders.AUTHORIZATION,tech))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(id));
        mvc.perform(post(base+"/accept").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ACCEPTED"));
        for(String state:List.of("IN_PROGRESS","ON_HOLD","IN_PROGRESS")) {
            mvc.perform(patch(base+"/status").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\""+state+"\"}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value(state));
        }
        mvc.perform(post(base+"/resolve").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                .content("{\"actualCause\":\"Loose cable\",\"resolution\":\"Reconnected and tested printer\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("RESOLVED"));
        mvc.perform(post(base+"/confirm").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isForbidden());
        mvc.perform(post(base+"/confirm").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED"));
        mvc.perform(get(base+"/timeline").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(9));
        assertThat(jdbc.queryForObject("select status from maintenance_requests where id=?",String.class,id)).isEqualTo("COMPLETED");
    }

    @Test void preventiveRequestRequiresChecklistAndAdminConfirmation() throws Exception {
        String admin=login("nm_admin"),tech=login("nm_tech"),user=login("nm_user");
        long schedule=jdbc.queryForObject("select id from maintenance_schedules where equipment_id=?",Long.class,equipmentId("DEMO-PC-001"));
        String detail=mvc.perform(get("/api/v1/maintenance-schedules/"+schedule).header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String generated=mvc.perform(post("/api/v1/maintenance-schedules/"+schedule+"/generate-request").header(HttpHeaders.AUTHORIZATION,admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"scheduledFor\":\""+JsonPath.read(detail,"$.data.nextDueAt")+"\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.requestType").value("PREVENTIVE"))
                .andExpect(jsonPath("$.data.status").value("ASSIGNED")).andReturn().getResponse().getContentAsString();
        long id=((Number)JsonPath.read(generated,"$.data.id")).longValue();String base="/api/v1/maintenance-requests/"+id;
        mvc.perform(get(base).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        mvc.perform(post(base+"/accept").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk());
        mvc.perform(patch(base+"/status").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"IN_PROGRESS\"}")).andExpect(status().isOk());
        String resolution="{\"actualCause\":\"Scheduled inspection\",\"resolution\":\"All checks passed\"}";
        mvc.perform(post(base+"/resolve").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON).content(resolution)).andExpect(status().isConflict());
        List<Long> items=jdbc.queryForList("select id from maintenance_checklist_items where request_id=? order by id",Long.class,id);
        assertThat(items).isNotEmpty();
        String results=items.stream().map(item->"{\"id\":"+item+",\"result\":\"PASS\"}").collect(java.util.stream.Collectors.joining(","));
        mvc.perform(put(base+"/checklist").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON).content("{\"items\":["+results+"]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.readyToResolve").value(true));
        mvc.perform(post(base+"/resolve").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON).content(resolution)).andExpect(status().isOk());
        mvc.perform(post(base+"/confirm").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED"));
    }

    @Test void seededAssignedRequestSupportsTheFullRepairAndConfirmationFlow() throws Exception {
        String user=login("nm_user"),tech=login("nm_tech");long id=requestId("Máy in bị kẹt giấy");
        mvc.perform(post("/api/v1/maintenance-requests/"+id+"/accept").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ACCEPTED"));
        mvc.perform(patch("/api/v1/maintenance-requests/"+id+"/status").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"IN_PROGRESS\"}")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/maintenance-requests/"+id+"/resolve").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON).content("{\"actualCause\":\"Con lăn bị mòn\",\"resolution\":\"Đã thay con lăn, in thử thành công\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("RESOLVED"));
        mvc.perform(post("/api/v1/maintenance-requests/"+id+"/confirm").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED"));
        mvc.perform(post("/api/v1/maintenance-requests/"+id+"/feedback").header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5,\"comment\":\"Máy in đã hoạt động tốt\"}")).andExpect(status().isCreated());
    }
}
