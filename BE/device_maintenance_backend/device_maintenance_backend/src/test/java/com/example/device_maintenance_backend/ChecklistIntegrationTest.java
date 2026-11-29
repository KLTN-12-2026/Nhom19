package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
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
class ChecklistIntegrationTest {
    private static final String TEMPLATES="/api/v1/checklist-templates";
    private static final String REQUESTS="/api/v1/maintenance-requests";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenService tokens;
    @Autowired EntityManager em;
    @Autowired Clock clock;
    private String admin,tech,otherTech,user;

    @BeforeEach void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(101,'user','unused','user@example.com','User',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','Technician',3,true,true,0),"
                + "(105,'other-tech','unused','other-tech@example.com','Other Technician',3,true,true,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true),(51,'Printers',true),(52,'Inactive',false)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values (500,'PC-500','Computer',50,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        admin=token(102,2); tech=token(103,3); otherTech=token(105,3); user=token(101,1);
    }
    private String token(long id,long role) { return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@example.com",null,"Account",role)); }
    private long idFrom(ResultActions result) throws Exception {
        String body=result.andReturn().getResponse().getContentAsString();
        return ((Number)JsonPath.read(body,"$.data.id")).longValue();
    }
    private String templateBody(String name) {
        return """
                {"categoryId":50,"name":"%s","items":[
                  {"instruction":"Inspect power","sortOrder":1,"required":true},
                  {"instruction":"Clean fans","sortOrder":2,"required":false}]}
                """.formatted(name);
    }
    private long createTemplate(String name) throws Exception {
        return idFrom(mvc.perform(post(TEMPLATES).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                .content(templateBody(name))).andExpect(status().isCreated()));
    }
    private long createJob(long templateId) throws Exception {
        Instant due=clock.instant().minus(1,ChronoUnit.HOURS).truncatedTo(ChronoUnit.MICROS);
        long schedule=idFrom(mvc.perform(post("/api/v1/maintenance-schedules").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"equipmentId":500,"templateId":%d,"preferredTechnicianId":103,"name":"Inspection",
                                 "intervalValue":1,"intervalUnit":"DAY","nextDueAt":"%s"}
                                """.formatted(templateId,due))).andExpect(status().isCreated()));
        return idFrom(mvc.perform(post("/api/v1/maintenance-schedules/"+schedule+"/generate-request").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isCreated()));
    }
    private void accept(long request) throws Exception {
        mvc.perform(post(REQUESTS+"/"+request+"/accept").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk());
    }
    private long requiredItem(long request) {
        return jdbc.queryForObject("select id from maintenance_checklist_items where request_id=? and sort_order=1",Long.class,request);
    }
    private ResultActions result(long request,long item,String value,String note,String authorization) throws Exception {
        String body="{\"items\":[{\"id\":"+item+",\"result\":\""+value+"\",\"note\":"+(note==null ? "null" : "\""+note+"\"")+"}]}";
        return mvc.perform(put(REQUESTS+"/"+request+"/checklist").header(HttpHeaders.AUTHORIZATION,authorization)
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
    private ResultActions resolve(long request) throws Exception {
        return mvc.perform(post(REQUESTS+"/"+request+"/resolve").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                .content("{\"actualCause\":\"Routine inspection\",\"resolution\":\"Work complete\"}"));
    }

    @Test void templateCrudListSearchAndDeactivationPreserveRows() throws Exception {
        long id=createTemplate("Computer 100% checklist");
        mvc.perform(get(TEMPLATES).header(HttpHeaders.AUTHORIZATION,tech).param("search","%").param("categoryId","50").param("active","true"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.data[0].itemCount").value(2));
        mvc.perform(get(TEMPLATES+"/"+id).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[0].instruction").value("Inspect power"))
                .andExpect(jsonPath("$.data.items[1].sortOrder").value(2));
        mvc.perform(put(TEMPLATES+"/"+id).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(templateBody("Updated checklist")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("Updated checklist"));
        mvc.perform(delete(TEMPLATES+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(delete(TEMPLATES+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(get(TEMPLATES+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false)).andExpect(jsonPath("$.data.items.length()").value(2));
        mvc.perform(put(TEMPLATES+"/"+id).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(templateBody("Reactivated").replace("\"items\"","\"active\":true,\"items\"")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.active").value(true));
    }

    @Test void modifyingTemplateDoesNotModifyExistingRequestSnapshotOrResults() throws Exception {
        long template=createTemplate("Original");
        long request=createJob(template); accept(request);
        long item=requiredItem(request);
        result(request,item,"PASS","Checked",tech).andExpect(status().isOk());
        mvc.perform(put(TEMPLATES+"/"+template).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryId\":50,\"name\":\"Revised\",\"items\":[{\"instruction\":\"New instruction\",\"sortOrder\":0}]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.items[0].instruction").value("New instruction"));
        em.clear();
        mvc.perform(get(REQUESTS+"/"+request+"/checklist").header(HttpHeaders.AUTHORIZATION,tech))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.items[0].instruction").value("Inspect power"))
                .andExpect(jsonPath("$.data.items[0].result").value("PASS"));
        assertThat(jdbc.queryForObject("select source_item_id from maintenance_checklist_items where id=?",Long.class,item)).isNull();
        assertThat(jdbc.queryForObject("select count(*) from checklist_template_items where template_id=?",Long.class,template)).isEqualTo(1);
    }

    @Test void categoryCannotChangeWhileAnActiveScheduleUsesTheTemplate() throws Exception {
        long template=createTemplate("Used template"); createJob(template);
        mvc.perform(put(TEMPLATES+"/"+template).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(templateBody("Wrong category").replace("\"categoryId\":50","\"categoryId\":51")))
                .andExpect(status().isConflict());
    }

    @Test void requiredResultsGateResolutionAndSetServerAuditFields() throws Exception {
        long request=createJob(createTemplate("Required checklist")); accept(request);
        long item=requiredItem(request);
        mvc.perform(patch(REQUESTS+"/"+request+"/status").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}")).andExpect(status().isOk());
        resolve(request).andExpect(status().isConflict());
        result(request,item,"FAIL","Loose power cable",tech).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.blockingRequiredCount").value(1)).andExpect(jsonPath("$.data.readyToResolve").value(false));
        resolve(request).andExpect(status().isConflict());
        result(request,item,"PASS","Reconnected and tested",tech).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.readyToResolve").value(true))
                .andExpect(jsonPath("$.data.items[0].checkedBy").value(103)).andExpect(jsonPath("$.data.items[0].checkedAt").isString());
        resolve(request).andExpect(status().isOk());
        result(request,item,"PENDING",null,tech).andExpect(status().isConflict());
    }

    @Test void notApplicableRequiresExplanationAndPendingClearsChecker() throws Exception {
        long request=createJob(createTemplate("NA checklist")); accept(request);
        long item=requiredItem(request);
        result(request,item,"NOT_APPLICABLE",null,tech).andExpect(status().isBadRequest());
        result(request,item,"FAIL",null,tech).andExpect(status().isBadRequest());
        result(request,item,"NOT_APPLICABLE","External power supply",tech).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.readyToResolve").value(true));
        result(request,item,"PENDING",null,tech).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.readyToResolve").value(false));
        assertThat(jdbc.queryForObject("select checked_by from maintenance_checklist_items where id=?",Long.class,item)).isNull();
        assertThat(jdbc.queryForObject("select checked_at from maintenance_checklist_items where id=?",java.sql.Timestamp.class,item)).isNull();
    }

    @Test void updateValidatesTheWholeBatchAndRejectsItemsFromAnotherRequest() throws Exception {
        long template=createTemplate("Atomic update");
        long first=createJob(template),second=createJob(template); accept(first);
        long firstItem=requiredItem(first),secondItem=requiredItem(second);
        mvc.perform(put(REQUESTS+"/"+first+"/checklist").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"id\":"+firstItem+",\"result\":\"PASS\"},{\"id\":"+secondItem+",\"result\":\"PASS\"}]}"))
                .andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select result from maintenance_checklist_items where id=?",String.class,firstItem)).isEqualTo("PENDING");
        mvc.perform(put(REQUESTS+"/"+first+"/checklist").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"id\":"+firstItem+",\"result\":\"PASS\"},{\"id\":"+firstItem+",\"result\":\"PASS\"}]}"))
                .andExpect(status().isBadRequest());
    }

    @Test void onlyAssignedTechnicianCanEditAndOnlyAfterAcceptance() throws Exception {
        long request=createJob(createTemplate("Ownership")); long item=requiredItem(request);
        result(request,item,"PASS",null,tech).andExpect(status().isConflict());
        result(request,item,"PASS",null,otherTech).andExpect(status().isForbidden());
        mvc.perform(get(REQUESTS+"/"+request+"/checklist").header(HttpHeaders.AUTHORIZATION,otherTech)).andExpect(status().isForbidden());
        accept(request);
        result(request,item,"PASS",null,admin).andExpect(status().isForbidden());
        result(request,item,"PASS",null,user).andExpect(status().isForbidden());
        mvc.perform(get(REQUESTS+"/"+request+"/checklist").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        mvc.perform(get(REQUESTS+"/"+request+"/checklist").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
    }

    @ParameterizedTest @ValueSource(strings={"{}","{\"items\":[]}","{\"items\":[null]}",
            "{\"items\":[{\"id\":0,\"result\":\"PASS\"}]}","{\"items\":[{\"id\":1,\"result\":\"INVALID\"}]}"})
    void invalidResultBodiesReturn400(String body) throws Exception {
        long request=createJob(createTemplate("Validation")); accept(request);
        mvc.perform(put(REQUESTS+"/"+request+"/checklist").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content(body)).andExpect(status().isBadRequest());
    }

    @Test void templateValidationRejectsMissingFieldsDuplicateOrderAndInactiveCategory() throws Exception {
        for(String body:List.of("{}","{\"categoryId\":50,\"name\":\"Empty\",\"items\":[]}",
                templateBody("Duplicate order").replace("\"sortOrder\":2","\"sortOrder\":1"),
                templateBody("Inactive category").replace("\"categoryId\":50","\"categoryId\":52"),
                templateBody("Missing category").replace("\"categoryId\":50","\"categoryId\":999"),
                templateBody("Blank instruction").replace("Inspect power"," "))) {
            mvc.perform(post(TEMPLATES).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    @ParameterizedTest @ValueSource(strings={"page=-1","size=0","size=101","categoryId=-1","active=invalid"})
    void templateListValidationReturns400(String input) throws Exception {
        String[] parts=input.split("=");
        mvc.perform(get(TEMPLATES).header(HttpHeaders.AUTHORIZATION,admin).param(parts[0],parts[1])).andExpect(status().isBadRequest());
    }

    @Test void invalidAndMissingIdsReturn400And404() throws Exception {
        mvc.perform(get(TEMPLATES+"/0").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
        mvc.perform(get(TEMPLATES+"/999").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(delete(TEMPLATES+"/999").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(get(REQUESTS+"/999/checklist").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
    }

    @Test void endpointsEnforceRolesAndAuthentication() throws Exception {
        long template=createTemplate("Roles");
        for(var request:List.of(post(TEMPLATES),put(TEMPLATES+"/"+template),delete(TEMPLATES+"/"+template))) {
            mvc.perform(request.header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isForbidden());
        }
        mvc.perform(get(TEMPLATES).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        for(var request:List.of(get(TEMPLATES),get(TEMPLATES+"/"+template),post(TEMPLATES),put(TEMPLATES+"/"+template),delete(TEMPLATES+"/"+template),
                get(REQUESTS+"/1/checklist"),put(REQUESTS+"/1/checklist"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
        }
    }
}
