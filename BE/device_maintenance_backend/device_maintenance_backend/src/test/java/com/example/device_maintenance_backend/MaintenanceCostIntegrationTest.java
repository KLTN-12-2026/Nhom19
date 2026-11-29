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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class MaintenanceCostIntegrationTest {
    private static final String COSTS="/api/v1/maintenance-costs";
    private static final String REQUESTS="/api/v1/maintenance-requests";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;
    @Autowired AccessTokenService tokens;
    private String admin,tech,otherTech,user;

    @BeforeEach void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(101,'user','unused','user@example.com','User',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','Technician',3,true,true,0),"
                + "(105,'other-tech','unused','other@example.com','Other Technician',3,true,true,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values (500,'PC-500','Computer',50,'ACTIVE'),(501,'PC-501','Other',50,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        jdbc.update("insert into maintenance_requests (id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at) values "
                + "(700,500,101,103,'CORRECTIVE','Accepted','Details','ACCEPTED',CURRENT_TIMESTAMP),"
                + "(701,500,101,105,'CORRECTIVE','Other technician','Details','ACCEPTED',CURRENT_TIMESTAMP),"
                + "(702,500,101,103,'CORRECTIVE','Assigned','Details','ASSIGNED',CURRENT_TIMESTAMP),"
                + "(703,500,101,103,'CORRECTIVE','In progress','Details','IN_PROGRESS',CURRENT_TIMESTAMP),"
                + "(704,500,101,103,'CORRECTIVE','Completed','Details','COMPLETED',CURRENT_TIMESTAMP),"
                + "(705,500,101,103,'CORRECTIVE','Cancelled','Details','CANCELLED',CURRENT_TIMESTAMP),"
                + "(706,500,101,null,'CORRECTIVE','Unassigned','Details','PENDING',CURRENT_TIMESTAMP),"
                + "(707,500,101,103,'CORRECTIVE','Resolved','Details','RESOLVED',CURRENT_TIMESTAMP),"
                + "(708,501,101,103,'CORRECTIVE','Other equipment','Details','ACCEPTED',CURRENT_TIMESTAMP)");
        admin=token(102,2); tech=token(103,3); otherTech=token(105,3); user=token(101,1);
    }
    private String token(long id,long role) { return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@example.com",null,"Account",role)); }
    private String body(String type,String amount) { return "{\"costType\":\""+type+"\",\"description\":\"Private labor charge\",\"amount\":"+amount+"}"; }
    private long create(long request,String authorization,String type,String amount) throws Exception {
        String response=mvc.perform(post(REQUESTS+"/"+request+"/costs").header(HttpHeaders.AUTHORIZATION,authorization)
                        .contentType(MediaType.APPLICATION_JSON).content(body(type,amount)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        return ((Number)JsonPath.read(response,"$.data.id")).longValue();
    }
    private ResultActions approve(long id) throws Exception { return mvc.perform(post(COSTS+"/"+id+"/approve").header(HttpHeaders.AUTHORIZATION,admin)); }
    private ResultActions reject(long id,String note) throws Exception {
        return mvc.perform(post(COSTS+"/"+id+"/reject").header(HttpHeaders.AUTHORIZATION,admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"note\":\""+note+"\"}"));
    }

    @Test void technicianCreatesAndUpdatesPendingCostAndAdminApprovesItOnce() throws Exception {
        long id=create(700,tech,"LABOR","100.10");
        mvc.perform(put(COSTS+"/"+id).header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content(body("MATERIAL","105.55")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.amount").value(105.55))
                .andExpect(jsonPath("$.data.createdBy").value(103));
        approve(id).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.reviewedBy").value(102)).andExpect(jsonPath("$.data.reviewedAt").isString());
        approve(id).andExpect(status().isConflict());
        reject(id,"Cannot reverse approval").andExpect(status().isConflict());
        mvc.perform(put(COSTS+"/"+id).header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content(body("LABOR","1.00"))).andExpect(status().isConflict());
        for(String token:List.of(admin,tech)) mvc.perform(delete(COSTS+"/"+id).header(HttpHeaders.AUTHORIZATION,token)).andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select amount from maintenance_costs where id=?",BigDecimal.class,id)).isEqualByComparingTo("105.55");
    }

    @Test void rejectionRequiresReasonAndMakesTheCostImmutable() throws Exception {
        long id=create(700,tech,"OTHER","40.00");
        for(String input:List.of("{}","{\"note\":\"   \"}")) {
            mvc.perform(post(COSTS+"/"+id+"/reject").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                            .content(input)).andExpect(status().isBadRequest());
        }
        reject(id,"Missing receipt").andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.reviewNote").value("Missing receipt"));
        mvc.perform(put(COSTS+"/"+id).header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content(body("OTHER","50.00"))).andExpect(status().isConflict());
        mvc.perform(delete(COSTS+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isConflict());
        approve(id).andExpect(status().isConflict());
    }

    @Test void pendingCostsCanBeDeletedByTheirCreatorOrAdmin() throws Exception {
        long first=create(700,tech,"OTHER","10.00"),second=create(701,otherTech,"OTHER","20.00");
        mvc.perform(delete(COSTS+"/"+first).header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isOk());
        mvc.perform(delete(COSTS+"/"+second).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select count(*) from maintenance_costs",Long.class)).isZero();
        approve(first).andExpect(status().isNotFound());
    }

    @Test void reassignmentDoesNotGiveNewTechnicianWriteAccessToOldTechniciansCosts() throws Exception {
        long id=create(700,tech,"LABOR","100.00");
        mvc.perform(post(REQUESTS+"/700/reassign").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"technicianId\":105}")).andExpect(status().isOk());
        for(String token:List.of(tech,otherTech)) {
            mvc.perform(put(COSTS+"/"+id).header(HttpHeaders.AUTHORIZATION,token).contentType(MediaType.APPLICATION_JSON)
                            .content(body("LABOR","1.00"))).andExpect(status().isForbidden());
            mvc.perform(delete(COSTS+"/"+id).header(HttpHeaders.AUTHORIZATION,token)).andExpect(status().isForbidden());
        }
        mvc.perform(get(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,otherTech))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(delete(COSTS+"/"+id).header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
    }

    @Test void onlyAssignedTechnicianMayDeclareOrReadCostsAndMustAcceptFirst() throws Exception {
        mvc.perform(get(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,otherTech)).andExpect(status().isForbidden());
        mvc.perform(get(REQUESTS+"/706/costs").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isForbidden());
        for(long id:List.of(701L,706L)) mvc.perform(post(REQUESTS+"/"+id+"/costs").header(HttpHeaders.AUTHORIZATION,tech)
                        .contentType(MediaType.APPLICATION_JSON).content(body("LABOR","10.00"))).andExpect(status().isForbidden());
        for(long id:List.of(702L,705L)) mvc.perform(post(REQUESTS+"/"+id+"/costs").header(HttpHeaders.AUTHORIZATION,tech)
                        .contentType(MediaType.APPLICATION_JSON).content(body("LABOR","10.00"))).andExpect(status().isConflict());
    }

    @ParameterizedTest @ValueSource(longs={703,704,707})
    void expensesCanBeDeclaredDuringAndAfterRepairForAdministrativeReview(long request) throws Exception {
        create(request,tech,"LABOR","10.00");
    }

    @Test void summariesKeepDecimalPrecisionSeparateReviewStatesAndRespectUtcFilters() throws Exception {
        long a=create(700,tech,"LABOR","100.10"),b=create(700,tech,"MATERIAL","50.20");
        long c=create(703,tech,"OTHER","25.25"),d=create(701,otherTech,"EXTERNAL_SERVICE","7.07");
        create(708,tech,"LABOR","999999.99");
        approve(a).andExpect(status().isOk()); approve(b).andExpect(status().isOk()); reject(d,"Not accepted").andExpect(status().isOk());
        jdbc.update("update maintenance_costs set created_at=? where id=?",LocalDateTime.parse("2026-01-01T00:00:00"),a);
        jdbc.update("update maintenance_costs set created_at=? where id=?",LocalDateTime.parse("2026-01-02T00:00:00"),b);
        jdbc.update("update maintenance_costs set created_at=? where id=?",LocalDateTime.parse("2026-01-03T00:00:00"),c);
        jdbc.update("update maintenance_costs set created_at=? where id=?",LocalDateTime.parse("2026-01-04T00:00:00"),d);
        em.clear();
        mvc.perform(get("/api/v1/equipment/500/cost-summary").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.currency").value("VND"))
                .andExpect(jsonPath("$.data.requestCount").value(3)).andExpect(jsonPath("$.data.totals.costCount").value(4))
                .andExpect(jsonPath("$.data.totals.approvedTotal").value(150.30))
                .andExpect(jsonPath("$.data.totals.pendingTotal").value(25.25)).andExpect(jsonPath("$.data.totals.rejectedTotal").value(7.07))
                .andExpect(jsonPath("$.data.totals.submittedTotal").value(182.62))
                .andExpect(jsonPath("$.data.byType.LABOR.approvedTotal").value(100.10));
        mvc.perform(get("/api/v1/devices/500/cost-summary").header(HttpHeaders.AUTHORIZATION,admin)
                        .param("from","2026-01-01T00:00:00Z").param("to","2026-01-02T00:00:00Z"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totals.costCount").value(1))
                .andExpect(jsonPath("$.data.totals.approvedTotal").value(100.10));
        mvc.perform(get(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,tech).param("status","APPROVED").param("costType","LABOR")
                        .param("from","2026-01-01T00:00:00Z").param("to","2026-01-02T00:00:00Z"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,admin).param("size","1").param("page","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test void summaryRemainsAvailableAfterEquipmentSoftDeletionAndEmptySummaryIsZero() throws Exception {
        mvc.perform(get("/api/v1/equipment/500/cost-summary").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.totals.approvedTotal").value(0));
        long id=create(700,tech,"LABOR","0.10"); approve(id).andExpect(status().isOk());
        mvc.perform(delete("/api/v1/devices/500").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/equipment/500/cost-summary").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.equipmentDeleted").value(true))
                .andExpect(jsonPath("$.data.totals.approvedTotal").value(0.10));
    }

    @Test void timelineDoesNotExposePrivateFinancialValuesOrReviewNotes() throws Exception {
        long id=create(700,tech,"LABOR","987654.32");
        mvc.perform(post(COSTS+"/"+id+"/approve").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"Confidential review\"}")).andExpect(status().isOk());
        String timeline=mvc.perform(get(REQUESTS+"/700/timeline").header(HttpHeaders.AUTHORIZATION,user))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(timeline).doesNotContain("987654.32","Private labor charge","Confidential review");
    }

    @ParameterizedTest @ValueSource(strings={"-0.01","0.001","10000000000000000","null"})
    void invalidMonetaryValuesAreRejectedBeforePersistence(String amount) throws Exception {
        mvc.perform(post(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content(body("LABOR",amount))).andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("select count(*) from maintenance_costs",Long.class)).isZero();
    }

    @Test void zeroAndMaximumDecimalAmountsAreAcceptedAndCannotSpoofReviewMetadata() throws Exception {
        create(700,tech,"LABOR","0");
        long id=create(700,tech,"MATERIAL","9999999999999999.99");
        assertThat(jdbc.queryForObject("select amount from maintenance_costs where id=?",BigDecimal.class,id)).isEqualByComparingTo("9999999999999999.99");
        mvc.perform(post(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content(body("OTHER","1.00").replace("\"amount\":1.00","\"amount\":1.00,\"createdBy\":102,\"status\":\"APPROVED\",\"reviewedBy\":102")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.createdBy").value(103))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test void invalidBodiesMissingIdsAndFiltersReturnClientErrors() throws Exception {
        for(String input:List.of("{}",body("INVALID","1.00"),body("LABOR","1.00").replace("Private labor charge"," "))) {
            mvc.perform(post(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON).content(input))
                    .andExpect(status().isBadRequest());
        }
        approve(999).andExpect(status().isNotFound()); approve(0).andExpect(status().isBadRequest());
        mvc.perform(get(REQUESTS+"/999/costs").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/equipment/999/cost-summary").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/equipment/500/cost-summary").header(HttpHeaders.AUTHORIZATION,admin)
                        .param("from","2026-02-01T00:00:00Z").param("to","2026-01-01T00:00:00Z"))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest @ValueSource(strings={"page=-1","size=0","size=101","status=INVALID","costType=INVALID"})
    void invalidListFiltersReturn400(String input) throws Exception {
        String[] parts=input.split("=");
        mvc.perform(get(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,tech).param(parts[0],parts[1])).andExpect(status().isBadRequest());
    }

    @Test void endpointsEnforceRolesOnBothSummaryRoutesAndRequireAuthentication() throws Exception {
        long id=create(700,tech,"LABOR","1.00");
        for(String token:List.of(user,tech)) {
            approveAs(id,token).andExpect(status().isForbidden());
            for(String route:List.of("equipment","devices")) mvc.perform(get("/api/v1/"+route+"/500/cost-summary")
                            .header(HttpHeaders.AUTHORIZATION,token)).andExpect(status().isForbidden());
        }
        mvc.perform(get(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isForbidden());
        mvc.perform(post(REQUESTS+"/700/costs").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(body("LABOR","1.00"))).andExpect(status().isForbidden());
        mvc.perform(put(COSTS+"/"+id).header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content(body("LABOR","1.00"))).andExpect(status().isForbidden());
        for(var request:List.of(get(REQUESTS+"/700/costs"),post(REQUESTS+"/700/costs"),put(COSTS+"/"+id),delete(COSTS+"/"+id),
                post(COSTS+"/"+id+"/approve"),post(COSTS+"/"+id+"/reject"),get("/api/v1/equipment/500/cost-summary"),get("/api/v1/devices/500/cost-summary"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
        }
    }
    private ResultActions approveAs(long id,String token) throws Exception { return mvc.perform(post(COSTS+"/"+id+"/approve").header(HttpHeaders.AUTHORIZATION,token)); }
}
