package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class MaintenanceFeedbackIntegrationTest {
    private static final String BASE="/api/v1/maintenance-requests/700/feedback";
    private static final String COMPLETE="/api/v1/maintenance-requests/700/confirm-with-feedback";
    private static final String CRITERIA="{\"quality\":5,\"timeliness\":4,\"attitude\":5,\"expertise\":4,\"comment\":\"  Great repair  \"}";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;
    @Autowired AccessTokenService tokens;
    private String user,otherUser,admin,tech,otherTech;

    @BeforeEach void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(101,'user','unused','user@example.com','User',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','Tech',3,true,true,0),"
                + "(104,'other-user','unused','other-user@example.com','Other user',1,true,false,0),"
                + "(105,'other-tech','unused','other-tech@example.com','Other tech',3,true,true,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values (500,'PC-500','Computer',50,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        jdbc.update("insert into maintenance_requests (id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at) "
                + "values (700,500,101,103,'CORRECTIVE','Completed repair','Details','COMPLETED',CURRENT_TIMESTAMP)");
        user=token(101,1); admin=token(102,2); tech=token(103,3); otherUser=token(104,1); otherTech=token(105,3);
    }
    private String token(long id,long role) { return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@example.com",null,"Account",role)); }
    private ResultActions create(String authorization,String body) throws Exception {
        return mvc.perform(post(BASE).header(HttpHeaders.AUTHORIZATION,authorization).contentType(MediaType.APPLICATION_JSON).content(body));
    }
    private ResultActions update(String authorization,String body) throws Exception {
        return mvc.perform(put(BASE).header(HttpHeaders.AUTHORIZATION,authorization).contentType(MediaType.APPLICATION_JSON).content(body));
    }
    private void submit() throws Exception { create(user,"{\"rating\":5,\"comment\":\"  Fixed well  \"}").andExpect(status().isCreated()); }
    @Test void residentCompletesAndRatesFourCriteriaTogether() throws Exception {
        jdbc.update("update maintenance_requests set status='RESOLVED' where id=700");
        mvc.perform(post(COMPLETE).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON).content(CRITERIA))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED"));
        em.flush();
        mvc.perform(get(BASE).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rating").value(5)).andExpect(jsonPath("$.data.averageRating").value(4.5)).andExpect(jsonPath("$.data.criteria.quality").value(5))
                .andExpect(jsonPath("$.data.criteria.timeliness").value(4)).andExpect(jsonPath("$.data.criteria.attitude").value(5))
                .andExpect(jsonPath("$.data.criteria.expertise").value(4)).andExpect(jsonPath("$.data.comment").value("Great repair"));
        assertThat(jdbc.queryForObject("select quality_rating from maintenance_feedback where request_id=700",Integer.class)).isEqualTo(5);
        mvc.perform(post(COMPLETE).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON).content(CRITERIA))
                .andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select count(*) from maintenance_feedback",Long.class)).isEqualTo(1);
    }
    @Test void completionRejectsUnauthorizedMissingAndInvalidRatingsWithoutClosingRequest() throws Exception {
        jdbc.update("update maintenance_requests set status='RESOLVED' where id=700");
        for(String auth:List.of(otherUser,admin,tech)) mvc.perform(post(COMPLETE).header(HttpHeaders.AUTHORIZATION,auth)
                .contentType(MediaType.APPLICATION_JSON).content(CRITERIA)).andExpect(status().isForbidden());
        for(String body:List.of("{}",CRITERIA.replace("\"quality\":5","\"quality\":0"),CRITERIA.replace("\"attitude\":5","\"attitude\":6"))) {
            mvc.perform(post(COMPLETE).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        assertThat(jdbc.queryForObject("select status from maintenance_requests where id=700",String.class)).isEqualTo("RESOLVED");
        assertThat(jdbc.queryForObject("select count(*) from maintenance_feedback",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from notifications",Long.class)).isZero();
    }
    @Test void editingDetailedFeedbackPreservesCriteriaAndDerivesOverallRating() throws Exception {
        create(user,"{\"rating\":1,\"criteria\":{\"quality\":5,\"timeliness\":4,\"attitude\":5,\"expertise\":4}}")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.rating").value(5));
        update(user,"{\"rating\":1,\"criteria\":{\"quality\":3,\"timeliness\":4,\"attitude\":3,\"expertise\":4}}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.rating").value(4))
                .andExpect(jsonPath("$.data.criteria.quality").value(3));
    }
    private ResultActions list(long id,String auth,String query) throws Exception {
        return mvc.perform(get("/api/v1/technicians/"+id+"/feedbacks"+query).header(HttpHeaders.AUTHORIZATION,auth));
    }
    @Test void ownerSubmitsReadsAndUpdatesFeedbackAndNotifiesAdminAndTechnician() throws Exception {
        submit();
        for(String auth:List.of(user,tech,admin)) {
            mvc.perform(get(BASE).header(HttpHeaders.AUTHORIZATION,auth)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.rating").value(5)).andExpect(jsonPath("$.data.comment").value("Fixed well"))
                    .andExpect(jsonPath("$.data.userId").value(101)).andExpect(jsonPath("$.data.technicianId").value(103));
        }
        assertThat(jdbc.queryForList("select user_id from notifications where event_type='FEEDBACK_CREATED'",Long.class))
                .containsExactlyInAnyOrder(102L,103L);
        update(user,"{\"rating\":4,\"comment\":\"Follow up\"}").andExpect(status().isOk()).andExpect(jsonPath("$.data.rating").value(4));
        em.flush();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_feedback",Long.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=700",Long.class)).isEqualTo(2);
        assertThat(jdbc.queryForList("select content from notifications",String.class)).allMatch(s -> !s.contains("Follow up") && !s.contains("Fixed well"));
        assertThat(jdbc.queryForObject("select status from maintenance_requests where id=700",String.class)).isEqualTo("COMPLETED");
    }
    @Test void duplicateSubmissionReturnsConflictWithoutDuplicateSideEffects() throws Exception {
        submit(); create(user,"{\"rating\":1}").andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select count(*) from maintenance_feedback",Long.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select count(*) from notifications",Long.class)).isEqualTo(2);
    }
    @Test void noOpUpdatePreservesTimestampAndDoesNotNotifyAgain() throws Exception {
        submit(); em.flush();
        var before=jdbc.queryForObject("select updated_at from maintenance_feedback",java.sql.Timestamp.class);
        update(user,"{\"rating\":5,\"comment\":\"Fixed well\"}").andExpect(status().isOk()); em.flush();
        assertThat(jdbc.queryForObject("select updated_at from maintenance_feedback",java.sql.Timestamp.class)).isEqualTo(before);
        assertThat(jdbc.queryForObject("select count(*) from notifications",Long.class)).isEqualTo(2);
    }
    @Test void otherAccountsCannotReadOrEditAndOnlyUsersCanSubmit() throws Exception {
        submit();
        for(String auth:List.of(otherUser,otherTech)) mvc.perform(get(BASE).header(HttpHeaders.AUTHORIZATION,auth)).andExpect(status().isForbidden());
        for(String auth:List.of(otherUser,tech,otherTech,admin)) {
            create(auth,"{\"rating\":4}").andExpect(status().isForbidden());
            update(auth,"{\"rating\":4}").andExpect(status().isForbidden());
        }
    }
    @ParameterizedTest @ValueSource(strings={"CREATED","PENDING","ASSIGNED","ACCEPTED","IN_PROGRESS","ON_HOLD","RESOLVED","REOPENED","CANCELLED","SELF_RESOLVED"})
    void onlyCompletedRepairsCanBeReviewed(String status) throws Exception {
        jdbc.update("update maintenance_requests set status=? where id=700",status);
        create(user,"{\"rating\":5}").andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select count(*) from maintenance_feedback",Long.class)).isZero();
    }
    @Test void completedRequestWithoutTechnicianCannotBeReviewed() throws Exception {
        jdbc.update("update maintenance_requests set technician_id=null where id=700");
        create(user,"{\"rating\":5}").andExpect(status().isConflict());
    }
    @ParameterizedTest @ValueSource(strings={"{}","{\"rating\":null}","{\"rating\":0}","{\"rating\":6}","{\"rating\":-1}","{\"rating\":\"abc\"}"})
    void rejectsInvalidRatings(String input) throws Exception {
        create(user,input).andExpect(status().isBadRequest()); update(user,input).andExpect(status().isBadRequest());
    }
    @Test void optionalCommentIsNormalizedAndLengthLimited() throws Exception {
        create(user,"{\"rating\":5,\"comment\":\""+"x".repeat(5001)+"\"}").andExpect(status().isBadRequest());
        create(user,"{\"rating\":5,\"comment\":\"   \"}").andExpect(status().isCreated()).andExpect(jsonPath("$.data.comment").isEmpty());
        update(user,"{\"rating\":3}").andExpect(status().isOk()).andExpect(jsonPath("$.data.comment").isEmpty());
    }
    @Test void missingFeedbackAndRequestReturn404AndInvalidIdReturns400() throws Exception {
        mvc.perform(get(BASE).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isNotFound());
        update(user,"{\"rating\":5}").andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/maintenance-requests/999/feedback").header(HttpHeaders.AUTHORIZATION,user)
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5}")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/maintenance-requests/0/feedback").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
    }
    @Test void listingIsPaginatedFilteredAndScopedToTechnicianOrAdmin() throws Exception {
        submit();
        for(String auth:List.of(tech,admin)) list(103,auth,"?rating=5&page=0&size=1").andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1)).andExpect(jsonPath("$.data[0].technicianId").value(103));
        list(103,admin,"?rating=4").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        list(103,tech,"?page=1&size=1").andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        list(105,otherTech,"").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        list(103,otherTech,"").andExpect(status().isForbidden()); list(103,user,"").andExpect(status().isForbidden());
        list(999,admin,"").andExpect(status().isNotFound()); list(101,admin,"").andExpect(status().isNotFound());
        for(String query:List.of("?rating=0","?rating=6","?page=-1","?size=0","?size=101")) list(103,admin,query).andExpect(status().isBadRequest());
    }
    @Test void reassignmentDoesNotTransferExistingRatingAndEditingRequiresCompletedNewCycle() throws Exception {
        submit(); em.flush(); em.clear();
        jdbc.update("update maintenance_requests set status='REOPENED',technician_id=105 where id=700");
        list(103,tech,"").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        list(105,otherTech,"").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        update(user,"{\"rating\":4}").andExpect(status().isConflict());
        em.clear(); jdbc.update("update maintenance_requests set status='COMPLETED' where id=700");
        update(user,"{\"rating\":4}").andExpect(status().isOk()).andExpect(jsonPath("$.data.technicianId").value(105));
        list(103,tech,"").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        list(105,otherTech,"").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
    }
    @Test void allEndpointsRequireAuthentication() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5}")).andExpect(status().isUnauthorized());
        mvc.perform(put(BASE).contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5}")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/technicians/103/feedbacks")).andExpect(status().isUnauthorized());
    }
}
