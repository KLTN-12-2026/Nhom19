package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import com.example.device_maintenance_backend.service.MaintenanceScheduleDispatcher;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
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
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class MaintenanceScheduleIntegrationTest {
    private static final String PATH="/api/v1/maintenance-schedules";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;
    @Autowired AccessTokenService tokens;
    @Autowired MaintenanceScheduleDispatcher dispatcher;
    @Autowired Clock clock;
    private String admin,tech,user;
    private Instant due;

    @BeforeEach void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(101,'user','unused','user@example.com','User',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','Technician',3,true,true,0),"
                + "(105,'unavailable','unused','unavailable@example.com','Unavailable',3,true,false,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true),(51,'Other',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values (500,'PC-500','Computer',50,'ACTIVE'),"
                + "(501,'PC-501','Other device',51,'ACTIVE'),(502,'PC-502','Retired',50,'RETIRED'),(503,'PC-503','Deleted',50,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        jdbc.update("update equipment set deleted_at=CURRENT_TIMESTAMP where id=503");
        jdbc.update("insert into checklist_templates (id,category_id,name,active,created_by) values "
                + "(900,50,'Computer checklist',true,102),(901,51,'Other checklist',true,102),(902,50,'Inactive',false,102)");
        jdbc.update("insert into checklist_template_items (id,template_id,instruction,sort_order,`required`) values "
                + "(1000,900,'Inspect power',1,true),(1001,900,'Clean fans',2,false)");
        admin=token(102,2); tech=token(103,3); user=token(101,1);
        due=clock.instant().minus(2,ChronoUnit.HOURS).truncatedTo(ChronoUnit.MICROS);
    }

    private String token(long id,long role) { return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@example.com",null,"Account",role)); }
    private String body(String name,Instant date,String unit,Long template,Long preferred) {
        return """
                {"equipmentId":500,"name":"%s","description":"Routine inspection","intervalValue":1,
                 "intervalUnit":"%s","nextDueAt":"%s","templateId":%s,"preferredTechnicianId":%s}
                """.formatted(name,unit,date,template,preferred);
    }
    private long create(String name,Instant date,String unit,Long template,Long preferred) throws Exception {
        String response=mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(body(name,date,unit,template,preferred)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.createdBy").value(102)).andReturn().getResponse().getContentAsString();
        return ((Number)JsonPath.read(response,"$.data.id")).longValue();
    }
    private ResultActions generate(long id,Instant occurrence) throws Exception {
        var request=post(PATH+"/"+id+"/generate-request").header(HttpHeaders.AUTHORIZATION,admin);
        if (occurrence!=null) request.contentType(MediaType.APPLICATION_JSON).content("{\"scheduledFor\":\""+occurrence+"\"}");
        return mvc.perform(request);
    }
    private void changeStatus(long id,String status) throws Exception {
        mvc.perform(patch(PATH+"/"+id+"/status").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\""+status+"\"}")).andExpect(status().isOk());
    }

    @Test void crudAndReadPermissionsMatchScheduleRoles() throws Exception {
        long id=create("Monthly plan",due,"MONTH",900L,103L);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,tech).param("status","ACTIVE").param("equipmentId","500"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.templateId").value(900));
        mvc.perform(put(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(body("Updated plan",due,"WEEK",null,null)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Updated plan"));
        changeStatus(id,"PAUSED");
        generate(id,due).andExpect(status().isConflict());
        changeStatus(id,"ACTIVE");
        mvc.perform(delete(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(delete(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("INACTIVE"));
        mvc.perform(patch(PATH+"/"+id+"/status").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACTIVE\"}")).andExpect(status().isConflict());
    }

    @Test void generationIsIdempotentSnapshotsChecklistAndIntegratesWithModuleNine() throws Exception {
        long id=create("Preventive plan",due,"DAY",900L,103L);
        String response=generate(id,due).andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.requestType").value("PREVENTIVE"))
                .andExpect(jsonPath("$.data.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.data.technicianId").value(103))
                .andExpect(jsonPath("$.data.scheduleId").value(id)).andReturn().getResponse().getContentAsString();
        long requestId=((Number)JsonPath.read(response,"$.data.id")).longValue();
        generate(id,due).andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(requestId));
        generate(id,null).andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select occurrence_index from maintenance_schedules where id=?",Long.class,id)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests where schedule_id=?",Long.class,id)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_checklist_items where request_id=?",Long.class,requestId)).isEqualTo(2);
        jdbc.update("update checklist_template_items set instruction='Changed template' where id=1000");
        assertThat(jdbc.queryForObject("select instruction from maintenance_checklist_items where request_id=? and sort_order=1",String.class,requestId))
                .isEqualTo("Inspect power");
        mvc.perform(post("/api/v1/maintenance-requests/"+requestId+"/accept").header(HttpHeaders.AUTHORIZATION,tech))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("ACCEPTED"));
        mvc.perform(get("/api/v1/maintenance-requests/"+requestId).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk());
        mvc.perform(delete(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests where id=?",Long.class,requestId)).isEqualTo(1);
    }

    @Test void unavailablePreferredTechnicianFallsBackToPending() throws Exception {
        long id=create("Unavailable preference",due,"DAY",null,105L);
        generate(id,due).andExpect(status().isCreated()).andExpect(jsonPath("$.data.status").value("PENDING"));
        assertThat(jdbc.queryForObject("select technician_id from maintenance_requests where schedule_id=?",Long.class,id)).isNull();
    }

    @Test void calendarKeepsMonthEndAnchorAndIncludesGeneratedOccurrences() throws Exception {
        int year=ZonedDateTime.now(clock).getYear()+1;
        Instant january=LocalDate.of(year,1,31).atTime(2,0).toInstant(ZoneOffset.UTC);
        Instant february=LocalDate.of(year,2,1).withDayOfMonth(LocalDate.of(year,2,1).lengthOfMonth()).atTime(2,0).toInstant(ZoneOffset.UTC);
        Instant march=LocalDate.of(year,3,31).atTime(2,0).toInstant(ZoneOffset.UTC);
        long id=create("Month end",january,"MONTH",null,null);
        generate(id,january).andExpect(status().isCreated());
        generate(id,february).andExpect(status().isCreated());
        mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.nextDueAt").value(march.toString()));
        mvc.perform(get(PATH+"/calendar").header(HttpHeaders.AUTHORIZATION,user)
                        .param("from",year+"-01-01T00:00:00Z").param("to",year+"-04-01T00:00:00Z"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].scheduledFor").value(january.toString()))
                .andExpect(jsonPath("$.data[1].scheduledFor").value(february.toString()))
                .andExpect(jsonPath("$.data[2].scheduledFor").value(march.toString()));
    }

    @Test void overdueRemainsVisibleAfterGenerationUntilTheJobIsCompleted() throws Exception {
        long id=create("Overdue",due,"DAY",null,103L);
        mvc.perform(get(PATH+"/overdue").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        String response=generate(id,due).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long requestId=((Number)JsonPath.read(response,"$.data.id")).longValue();
        changeStatus(id,"PAUSED");
        mvc.perform(get(PATH+"/overdue").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.data[0].hasOpenRequest").value(true));
        mvc.perform(post("/api/v1/maintenance-requests/"+requestId+"/accept").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk());
        mvc.perform(patch("/api/v1/maintenance-requests/"+requestId+"/status").header(HttpHeaders.AUTHORIZATION,tech)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"IN_PROGRESS\"}")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/maintenance-requests/"+requestId+"/resolve").header(HttpHeaders.AUTHORIZATION,tech)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"actualCause\":\"Routine maintenance\",\"resolution\":\"Inspection complete\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/maintenance-requests/"+requestId+"/confirm").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(get(PATH+"/overdue").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
    }

    @Test void upcomingIncludesEarlyGeneratedJobsAndFuturePlans() throws Exception {
        Instant future=clock.instant().plus(2,ChronoUnit.DAYS).truncatedTo(ChronoUnit.MICROS);
        long id=create("Upcoming",future,"MONTH",null,null);
        generate(id,null).andExpect(status().isConflict());
        mvc.perform(get(PATH+"/upcoming").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        generate(id,future).andExpect(status().isCreated());
        mvc.perform(get(PATH+"/upcoming").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.data[0].hasOpenRequest").value(true));
    }

    @Test void dispatcherGeneratesOnlyDueActivePlansAndRecordsSystemActor() throws Exception {
        long id=create("Due active",due,"DAY",null,null);
        long paused=create("Due paused",due,"DAY",null,null); changeStatus(paused,"PAUSED");
        create("Future",due.plus(3,ChronoUnit.DAYS),"DAY",null,null);
        assertThat(dispatcher.dispatch()).isEqualTo(1);
        assertThat(dispatcher.dispatch()).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests where schedule_id=?",Long.class,id)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where changed_by is null",Long.class)).isEqualTo(1);
    }

    @Test void badTemplateDoesNotAdvanceScheduleAndDispatcherContinuesOtherPlans() throws Exception {
        long broken=create("Broken plan",due,"DAY",900L,null);
        long good=create("Good plan",due,"DAY",null,null);
        jdbc.update("update checklist_templates set active=false where id=900"); em.clear();
        generate(broken,due).andExpect(status().isBadRequest());
        assertThat(dispatcher.dispatch()).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests where schedule_id=?",Long.class,broken)).isZero();
        assertThat(jdbc.queryForObject("select occurrence_index from maintenance_schedules where id=?",Long.class,broken)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_requests where schedule_id=?",Long.class,good)).isEqualTo(1);
    }

    @ParameterizedTest @ValueSource(longs={901,902,999})
    void invalidTemplatesAreRejected(long template) throws Exception {
        mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(body("Invalid template",due,"DAY",template,null))).andExpect(status().isBadRequest());
    }

    @Test void invalidEquipmentAndPreferredTechnicianAreRejected() throws Exception {
        mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(body("Wrong role",due,"DAY",null,101L))).andExpect(status().isBadRequest());
        for(long equipment:List.of(503L,999L)) mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(body("Missing device",due,"DAY",null,null).replace("\"equipmentId\":500","\"equipmentId\":"+equipment)))
                .andExpect(status().isNotFound());
        mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(body("Retired device",due,"DAY",null,null).replace("\"equipmentId\":500","\"equipmentId\":502")))
                .andExpect(status().isConflict());
    }

    @Test void invalidBodiesAndUnsupportedDatesAreRejected() throws Exception {
        for(String input:List.of("{}",body(" ",due,"DAY",null,null),body("Invalid interval",due,"DAY",null,null).replace("\"intervalValue\":1","\"intervalValue\":0"),
                body("Invalid unit",due,"INVALID",null,null),body("Date overflow",Instant.parse("9999-12-31T00:00:00Z"),"YEAR",null,null))) {
            mvc.perform(post(PATH).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON).content(input)).andExpect(status().isBadRequest());
        }
    }

    @Test void generationRejectsWrongOccurrenceMissingScheduleAndInvalidBodies() throws Exception {
        long id=create("Occurrence check",due,"DAY",null,null);
        generate(id,due.plus(1,ChronoUnit.DAYS)).andExpect(status().isConflict());
        mvc.perform(post(PATH+"/"+id+"/generate-request").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
        generate(999,due).andExpect(status().isNotFound());
        mvc.perform(get(PATH+"/0").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
    }

    @ParameterizedTest @ValueSource(strings={"page=-1","size=0","size=101","status=INVALID","equipmentId=-1"})
    void invalidListParametersReturn400(String input) throws Exception {
        String[] parts=input.split("=");
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,admin).param(parts[0],parts[1])).andExpect(status().isBadRequest());
    }

    @Test void invalidCalendarAndUpcomingRangesAreRejected() throws Exception {
        mvc.perform(get(PATH+"/calendar").header(HttpHeaders.AUTHORIZATION,user).param("from",due.toString()).param("to",due.minusSeconds(1).toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(get(PATH+"/calendar").header(HttpHeaders.AUTHORIZATION,user).param("from",due.toString()).param("to",due.plus(367,ChronoUnit.DAYS).toString()))
                .andExpect(status().isBadRequest());
        mvc.perform(get(PATH+"/upcoming").header(HttpHeaders.AUTHORIZATION,tech).param("days","0")).andExpect(status().isBadRequest());
    }

    @Test void endpointsEnforceReadWriteRolesAndRequireAuthentication() throws Exception {
        long id=create("Security",due,"DAY",null,null);
        for(String suffix:List.of("","/"+id,"/upcoming","/overdue","/calendar?from=2026-01-01T00:00:00Z&to=2026-02-01T00:00:00Z")) {
            mvc.perform(get(PATH+suffix).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().is(suffix.startsWith("/calendar") ? 200 : 403));
            mvc.perform(get(PATH+suffix)).andExpect(status().isUnauthorized());
        }
        for(String token:List.of(user,tech)) for(var request:List.of(post(PATH),put(PATH+"/"+id),delete(PATH+"/"+id),
                patch(PATH+"/"+id+"/status"),post(PATH+"/"+id+"/generate-request"))) {
            mvc.perform(request.header(HttpHeaders.AUTHORIZATION,token).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isForbidden());
        }
        for(var request:List.of(post(PATH),put(PATH+"/"+id),delete(PATH+"/"+id),patch(PATH+"/"+id+"/status"),post(PATH+"/"+id+"/generate-request"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
        }
    }
}
