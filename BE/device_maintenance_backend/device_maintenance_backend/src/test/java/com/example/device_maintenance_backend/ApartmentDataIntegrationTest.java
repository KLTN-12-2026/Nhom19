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
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class ApartmentDataIntegrationTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired DataSource dataSource;
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder encoder;
    @BeforeAll static void utc(@Autowired JdbcTemplate jdbc) {
        jdbc.execute("CREATE ALIAS IF NOT EXISTS UTC_TIMESTAMP FOR 'com.example.device_maintenance_backend.DemoDataIntegrationTest.utcTimestamp'");
    }
    @BeforeEach void seed() {
        jdbc.update("insert into role(role_id,description) values (1,'Chủ sở hữu'),(2,'Quản trị viên'),(3,'Kỹ thuật viên')");
        String password=encoder.encode("Apartment@Test123");
        for(Object[] row:List.of(new Object[]{2L,"admin",2L},new Object[]{3L,"trungml",3L},new Object[]{4L,"trung123",1L},new Object[]{12L,"vandiep",1L})) {
            jdbc.update("insert into `user`(user_id,user_name,password,email,full_name,role_id,active,available,token_version) values (?,?,?,?,?,?,true,?,0)",
                    row[0],row[1],password,row[1]+"@test.invalid",row[1],row[2],row[2].equals(3L));
        }
        var script=new ResourceDatabasePopulator(new ClassPathResource("db/fixtures/apartment_maintenance_data.sql"));
        script.setSqlScriptEncoding("UTF-8");script.execute(dataSource);
    }
    private String login(String username) throws Exception {
        var body=mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"identifier\":\""+username+"\",\"password\":\"Apartment@Test123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer "+JsonPath.read(body,"$.data.accessToken");
    }
    private long request(String status) {return jdbc.queryForObject("select min(id) from maintenance_requests where status=?",Long.class,status);}

    @Test void applianceOwnershipAndAllRelatedRecordsAreConsistent() {
        assertThat(jdbc.queryForObject("select count(*) from equipment_categories",Long.class)).isEqualTo(12);
        assertThat(jdbc.queryForObject("select count(*) from equipment",Long.class)).isEqualTo(24);
        assertThat(jdbc.queryForObject("select count(distinct code) from equipment",Long.class)).isEqualTo(24);
        assertThat(jdbc.queryForObject("select count(*) from equipment where owner_id is null or technician_id is not null",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests r join equipment e on e.id=r.equipment_id where r.requester_id<>e.owner_id",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests where status in ('CREATED','PENDING') and technician_id is not null",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests where status not in ('CREATED','PENDING') and technician_id is null",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_checklist_items c join maintenance_requests r on r.id=c.request_id where r.status in ('RESOLVED','COMPLETED') and c.result<>'PASS'",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_feedback f join maintenance_requests r on r.id=f.request_id where f.user_id<>r.requester_id or f.technician_id<>r.technician_id or r.status<>'COMPLETED'",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from technical_documents where size_bytes<>octet_length(content)",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_attachments a join maintenance_attachment_contents c on c.attachment_id=a.id where a.size_bytes<>octet_length(c.content)",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_schedules where anchor_due_at<>next_due_at or occurrence_index<>0",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history h join maintenance_requests r on r.id=h.request_id where h.new_status='COMPLETED' and h.changed_by<>r.requester_id",Long.class)).isZero();
    }

    @Test void residentsSeeOwnAppliancesAndTechnicianSeesAssignedRepairs() throws Exception {
        String owner=login("trung123"),other=login("vandiep"),admin=login("admin"),tech=login("trungml");
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,owner)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(12));
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,other)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(12));
        mvc.perform(get("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(24));
        mvc.perform(get("/api/v1/maintenance-requests/my").header(HttpHeaders.AUTHORIZATION,owner)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(5));
        mvc.perform(get("/api/v1/maintenance-requests/my").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(7));
        long equipment=jdbc.queryForObject("select min(id) from equipment where owner_id=4",Long.class);
        mvc.perform(get("/api/v1/equipment/"+equipment+"/qr-code").header(HttpHeaders.AUTHORIZATION,owner)).andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG));
        mvc.perform(get("/api/v1/devices/"+equipment).header(HttpHeaders.AUTHORIZATION,other)).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/maintenance-requests/"+request("IN_PROGRESS")+"/comments").header(HttpHeaders.AUTHORIZATION,owner)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
    }

    @Test void seededRequestsSupportAssignmentAndOwnerConfirmation() throws Exception {
        String admin=login("admin"),tech=login("trungml"),owner=login("trung123");
        long pending=request("PENDING");
        mvc.perform(post("/api/v1/maintenance-requests/"+pending+"/assign").header(HttpHeaders.AUTHORIZATION,admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"technicianId\":3}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ASSIGNED"));
        mvc.perform(post("/api/v1/maintenance-requests/"+pending+"/accept").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk());
        long resolved=request("RESOLVED");
        mvc.perform(post("/api/v1/maintenance-requests/"+resolved+"/confirm").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/maintenance-requests/"+resolved+"/confirm").header(HttpHeaders.AUTHORIZATION,owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED"));
    }
}
