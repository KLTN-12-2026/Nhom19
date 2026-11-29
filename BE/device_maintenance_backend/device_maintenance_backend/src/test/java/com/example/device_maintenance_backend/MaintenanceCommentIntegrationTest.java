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
class MaintenanceCommentIntegrationTest {
    private static final String BASE="/api/v1/maintenance-requests/700/comments";
    private static final String COMMENTS="/api/v1/maintenance-comments/";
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
                + "values (700,500,101,103,'CORRECTIVE','Repair','Details','IN_PROGRESS',CURRENT_TIMESTAMP),"
                + "(701,500,104,105,'CORRECTIVE','Other repair','Details','IN_PROGRESS',CURRENT_TIMESTAMP)");
        user=token(101,1); admin=token(102,2); tech=token(103,3); otherUser=token(104,1); otherTech=token(105,3);
    }
    private String token(long id,long role) { return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@example.com",null,"Account",role)); }
    private ResultActions postBody(String auth,String body) throws Exception {
        return mvc.perform(post(BASE).header(HttpHeaders.AUTHORIZATION,auth).contentType(MediaType.APPLICATION_JSON).content(body));
    }
    private long create(String auth,String content) throws Exception {
        var response=postBody(auth,"{\"content\":\""+content+"\"}").andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number)JsonPath.read(response,"$.data.id")).longValue();
    }
    private ResultActions edit(long id,String auth,String body) throws Exception {
        return mvc.perform(put(COMMENTS+id).header(HttpHeaders.AUTHORIZATION,auth).contentType(MediaType.APPLICATION_JSON).content(body));
    }
    private ResultActions remove(long id,String auth) throws Exception {
        return mvc.perform(delete(COMMENTS+id).header(HttpHeaders.AUTHORIZATION,auth));
    }
    private ResultActions list(String auth,String query) throws Exception {
        return mvc.perform(get(BASE+query).header(HttpHeaders.AUTHORIZATION,auth));
    }

    @Test void participantsCanSendReadEditOwnAndDeleteOwnComments() throws Exception {
        long[] ids={101,102,103}; int index=0;
        for(String auth:List.of(user,admin,tech)) {
            long id=create(auth,"  Original content  ");
            list(auth,"").andExpect(status().isOk()).andExpect(jsonPath("$.data["+index+"].userId").value(ids[index]))
                    .andExpect(jsonPath("$.data["+index+"].content").value("Original content"));
            edit(id,auth,"{\"content\":\"Edited content\"}").andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(id))
                    .andExpect(jsonPath("$.data.content").value("Edited content"));
            index++;
        }
        var own=jdbc.queryForList("select id from maintenance_comments where user_id=101",Long.class);
        remove(own.getFirst(),user).andExpect(status().isOk());
        list(user,"").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2));
        assertThat(jdbc.queryForObject("select deleted_at is not null from maintenance_comments where id=?",Boolean.class,own.getFirst())).isTrue();
        assertThat(jdbc.queryForObject("select status from maintenance_requests where id=700",String.class)).isEqualTo("IN_PROGRESS");
    }
    @Test void onlyAuthorCanEditAndAdminCanModerateBySoftDeletion() throws Exception {
        long id=create(user,"Private message");
        edit(id,admin,"{\"content\":\"Overwrite\"}").andExpect(status().isForbidden());
        edit(id,tech,"{\"content\":\"Overwrite\"}").andExpect(status().isForbidden());
        remove(id,tech).andExpect(status().isForbidden());
        remove(id,admin).andExpect(status().isOk());
        edit(id,user,"{\"content\":\"Restore\"}").andExpect(status().isNotFound());
        remove(id,user).andExpect(status().isNotFound());
        list(user,"").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        assertThat(jdbc.queryForObject("select content from maintenance_comments where id=?",String.class,id)).isEqualTo("Private message");
    }
    @Test void unrelatedAccountsCannotAccessConversationOrMutateItsComments() throws Exception {
        long id=create(user,"Private message");
        for(String auth:List.of(otherUser,otherTech)) {
            list(auth,"").andExpect(status().isForbidden());
            postBody(auth,"{\"content\":\"Intrusion\"}").andExpect(status().isForbidden());
            edit(id,auth,"{\"content\":\"Intrusion\"}").andExpect(status().isForbidden());
            remove(id,auth).andExpect(status().isForbidden());
        }
    }
    @Test void unassignedCandidateTechniciansCannotReadOrPostComments() throws Exception {
        create(user,"Private message"); em.flush(); em.clear();
        jdbc.update("update maintenance_requests set status='PENDING',technician_id=null where id=700");
        for(String auth:List.of(tech,otherTech)) {
            list(auth,"").andExpect(status().isForbidden());
            postBody(auth,"{\"content\":\"Candidate message\"}").andExpect(status().isForbidden());
        }
        list(user,"").andExpect(status().isOk()); list(admin,"").andExpect(status().isOk());
    }
    @Test void reassignedTechnicianLosesAccessEvenToTheirOwnComments() throws Exception {
        long id=create(tech,"Work update"); em.flush(); em.clear();
        jdbc.update("update maintenance_requests set technician_id=105 where id=700");
        list(tech,"").andExpect(status().isForbidden());
        edit(id,tech,"{\"content\":\"Old technician update\"}").andExpect(status().isForbidden());
        remove(id,tech).andExpect(status().isForbidden());
        list(otherTech,"").andExpect(status().isOk()).andExpect(jsonPath("$.data[0].userId").value(103));
        edit(id,otherTech,"{\"content\":\"New technician edit\"}").andExpect(status().isForbidden());
    }
    @ParameterizedTest @ValueSource(strings={"{}","{\"content\":null}","{\"content\":\"\"}","{\"content\":\"   \"}","{\"content\":\"\\n\\t\"}"})
    void rejectsEmptyCommentsOnCreateAndUpdate(String body) throws Exception {
        long id=create(user,"Valid message");
        postBody(user,body).andExpect(status().isBadRequest()); edit(id,user,body).andExpect(status().isBadRequest());
    }
    @Test void enforcesContentLengthAndUsesAuthenticatedAuthor() throws Exception {
        postBody(user,"{\"content\":\""+"x".repeat(5001)+"\"}").andExpect(status().isBadRequest());
        postBody(user,"{\"content\":\"Test\",\"userId\":102,\"requestId\":701}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.userId").value(101)).andExpect(jsonPath("$.data.requestId").value(700));
        long id=jdbc.queryForObject("select id from maintenance_comments",Long.class);
        edit(id,user,"{\"content\":\""+"x".repeat(5001)+"\"}").andExpect(status().isBadRequest());
    }
    @Test void listIsChronologicalPaginatedAndExcludesOtherRequestsAndDeletedComments() throws Exception {
        long first=create(user,"First"),second=create(tech,"Second"),third=create(admin,"Third");
        jdbc.update("insert into maintenance_comments (request_id,user_id,content,created_at,updated_at) values (701,104,'Other request',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)");
        remove(second,tech).andExpect(status().isOk());
        em.flush();
        // Equal timestamps still have a deterministic order.
        jdbc.update("update maintenance_comments set created_at='2026-01-01 00:00:00' where request_id=700");
        em.clear();
        list(user,"?page=0&size=1").andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.data[0].id").value(first));
        list(user,"?page=1&size=1").andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(third));
        list(user,"?page=2&size=1").andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        for(String query:List.of("?page=-1","?size=0","?size=101")) list(user,query).andExpect(status().isBadRequest());
    }
    @Test void notificationsAndAuditContainNoCommentTextAndNoOpEditDoesNotDuplicateThem() throws Exception {
        long id=create(user,"Sensitive conversation"); em.flush();
        var updatedAt=jdbc.queryForObject("select updated_at from maintenance_comments where id=?",java.sql.Timestamp.class,id);
        edit(id,user,"{\"content\":\"  Sensitive conversation  \"}").andExpect(status().isOk()); em.flush();
        assertThat(jdbc.queryForObject("select updated_at from maintenance_comments where id=?",java.sql.Timestamp.class,id)).isEqualTo(updatedAt);
        assertThat(jdbc.queryForList("select user_id from notifications where event_type='COMMENT_CREATED'",Long.class)).containsExactlyInAnyOrder(102L,103L);
        assertThat(jdbc.queryForObject("select count(*) from notifications",Long.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history",Long.class)).isEqualTo(1);
        edit(id,user,"{\"content\":\"Another sensitive message\"}").andExpect(status().isOk());
        remove(id,admin).andExpect(status().isOk());
        assertThat(jdbc.queryForList("select content from notifications",String.class)).allMatch(s -> !s.contains("sensitive") && !s.contains("Sensitive"));
        assertThat(jdbc.queryForList("select note from maintenance_status_history",String.class)).allMatch(s -> !s.contains("sensitive") && !s.contains("Sensitive"));
        assertThat(jdbc.queryForList("select user_id from notifications where event_type='COMMENT_DELETED'",Long.class)).containsExactlyInAnyOrder(101L,103L);
    }
    @ParameterizedTest @ValueSource(strings={"CREATED","PENDING","IN_PROGRESS","RESOLVED","COMPLETED","CANCELLED"})
    void participantsCanContinueConversationThroughoutRequestLifecycle(String state) throws Exception {
        jdbc.update("update maintenance_requests set status=? where id=700",state);
        long id=create(user,"Follow up");
        edit(id,user,"{\"content\":\"Updated follow up\"}").andExpect(status().isOk());
        remove(id,user).andExpect(status().isOk());
    }
    @Test void missingAndInvalidIdsReturnAppropriateErrors() throws Exception {
        mvc.perform(get("/api/v1/maintenance-requests/999/comments").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/maintenance-requests/999/comments").header(HttpHeaders.AUTHORIZATION,admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Test\"}")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/maintenance-requests/0/comments").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isBadRequest());
        edit(999,user,"{\"content\":\"Test\"}").andExpect(status().isNotFound()); remove(999,user).andExpect(status().isNotFound());
        edit(0,user,"{\"content\":\"Test\"}").andExpect(status().isBadRequest()); remove(0,user).andExpect(status().isBadRequest());
    }
    @Test void allEndpointsRequireAuthentication() throws Exception {
        long id=create(user,"Test");
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Test\"}")).andExpect(status().isUnauthorized());
        mvc.perform(put(COMMENTS+id).contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Test\"}")).andExpect(status().isUnauthorized());
        mvc.perform(delete(COMMENTS+id)).andExpect(status().isUnauthorized());
    }
}
