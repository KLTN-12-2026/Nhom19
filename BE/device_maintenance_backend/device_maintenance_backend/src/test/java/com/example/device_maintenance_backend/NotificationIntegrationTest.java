package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.entity.AppNotification;
import com.example.device_maintenance_backend.repository.NotificationRepository;
import com.example.device_maintenance_backend.repository.UserRepository;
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
class NotificationIntegrationTest {
    private static final String PATH="/api/v1/notifications";
    private static final String REQUESTS="/api/v1/maintenance-requests";
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired NotificationRepository notifications;
    @Autowired UserRepository users;
    @Autowired AccessTokenService tokens;
    @Autowired MaintenanceScheduleDispatcher dispatcher;
    @Autowired EntityManager em;
    @Autowired Clock clock;
    private String user,otherUser,admin,tech;

    @BeforeEach void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(101,'user','unused','user@example.com','User',1,true,false,0),"
                + "(102,'admin','unused','admin@example.com','Admin',2,true,false,0),"
                + "(103,'tech','unused','tech@example.com','Technician',3,true,true,0),"
                + "(104,'other-user','unused','other-user@example.com','Other',1,true,false,0),"
                + "(105,'other-tech','unused','other-tech@example.com','Other Technician',3,true,true,0),"
                + "(106,'other-admin','unused','other-admin@example.com','Other Admin',2,true,false,0),"
                + "(107,'locked-admin','unused','locked-admin@example.com','Locked Admin',2,false,false,0),"
                + "(108,'deleted-admin','unused','deleted-admin@example.com','Deleted Admin',2,true,false,0)");
        jdbc.update("update `user` set deleted_at=CURRENT_TIMESTAMP where user_id=108");
        jdbc.update("insert into equipment_categories (id,name,active) values (50,'Computers',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values (500,'PC-500','Computer',50,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        user=token(101,1); admin=token(102,2); tech=token(103,3); otherUser=token(104,1);
    }
    private String token(long id,long role) { return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@example.com",null,"Account",role)); }
    private long idFrom(ResultActions result) throws Exception { return ((Number)JsonPath.read(result.andReturn().getResponse().getContentAsString(),"$.data.id")).longValue(); }
    private AppNotification notice(long owner,String event,Instant created) {
        return notifications.saveAndFlush(new AppNotification(users.getReferenceById(owner),null,null,event,"Notification","Notification content",created));
    }
    private long createRequest() throws Exception {
        return idFrom(mvc.perform(post(REQUESTS).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":500,\"title\":\"Private issue\",\"description\":\"Private details\"}")).andExpect(status().isCreated()));
    }
    private ResultActions action(long id,String name,String authorization,String body) throws Exception {
        var request=post(REQUESTS+"/"+id+"/"+name).header(HttpHeaders.AUTHORIZATION,authorization);
        if (body!=null) request.contentType(MediaType.APPLICATION_JSON).content(body);
        return mvc.perform(request);
    }
    private void assign(long id) throws Exception {
        action(id,"escalate",user,null).andExpect(status().isOk());
        action(id,"assign",admin,"{\"technicianId\":103}").andExpect(status().isOk());
    }
    private long eventCount(long request,String event) { return jdbc.queryForObject("select count(*) from notifications where request_id=? and event_type=?",Long.class,request,event); }

    @Test void listFiltersOwnerAndReadStatusWithoutMarkingViewedNotifications() throws Exception {
        var now=clock.instant();
        long unread=notice(101,"REQUEST_CREATED",now.minusSeconds(7200)).getId();
        var read=notice(101,"REQUEST_UPDATED",now.minusSeconds(3600)); read.markRead(now.minusSeconds(1800)); notifications.saveAndFlush(read);
        var deleted=notice(101,"REQUEST_CREATED",now); deleted.softDelete(now); notifications.saveAndFlush(deleted);
        notice(104,"REQUEST_CREATED",now);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("userId","104"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(2)).andExpect(jsonPath("$.data[0].id").value(read.getId()));
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("unread","true").param("eventType","REQUEST_CREATED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("unread","false").param("size","1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(get(PATH+"/"+unread).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.read").value(false));
        mvc.perform(get(PATH+"/unread-count").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.count").value(1));
    }

    @Test void readIsIdempotentAndReadAllOnlyAffectsOwnLiveUnreadRows() throws Exception {
        var now=clock.instant(); long first=notice(101,"REQUEST_CREATED",now).getId();
        notice(101,"REQUEST_UPDATED",now); long other=notice(104,"REQUEST_CREATED",now).getId();
        var deleted=notice(101,"REQUEST_CREATED",now); deleted.softDelete(now); notifications.saveAndFlush(deleted);
        String body=mvc.perform(patch(PATH+"/"+first+"/read").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.read").value(true)).andReturn().getResponse().getContentAsString();
        String originalRead=JsonPath.read(body,"$.data.readAt"); em.clear();
        mvc.perform(patch(PATH+"/"+first+"/read").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.readAt").value(originalRead));
        mvc.perform(patch(PATH+"/read-all").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updatedCount").value(1));
        mvc.perform(patch(PATH+"/read-all").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updatedCount").value(0));
        assertThat(jdbc.queryForObject("select read_at from notifications where id=?",java.sql.Timestamp.class,other)).isNull();
        assertThat(jdbc.queryForObject("select read_at from notifications where id=?",java.sql.Timestamp.class,deleted.getId())).isNull();
        mvc.perform(get(PATH+"/unread-count").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.count").value(0));
    }

    @Test void softDeletionPreservesRowAndDoesNotLeakNotificationOwnership() throws Exception {
        long id=notice(101,"REQUEST_CREATED",clock.instant()).getId();
        for(String outsider:List.of(otherUser,admin,tech)) {
            mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,outsider)).andExpect(status().isNotFound());
            mvc.perform(patch(PATH+"/"+id+"/read").header(HttpHeaders.AUTHORIZATION,outsider)).andExpect(status().isNotFound());
            mvc.perform(delete(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,outsider)).andExpect(status().isNotFound());
        }
        mvc.perform(delete(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk());
        mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isNotFound());
        mvc.perform(patch(PATH+"/"+id+"/read").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select count(*) from notifications where id=? and deleted_at is not null",Long.class,id)).isEqualTo(1);
        mvc.perform(get(PATH+"/unread-count").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.count").value(0));
    }

    @ParameterizedTest @ValueSource(longs={1,2,3})
    void allThreeRolesCanManageTheirOwnNotifications(long role) throws Exception {
        long owner=100+role; long id=notice(owner,"REQUEST_CREATED",clock.instant()).getId(); String token=token(owner,role);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,token)).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        mvc.perform(patch(PATH+"/"+id+"/read").header(HttpHeaders.AUTHORIZATION,token)).andExpect(status().isOk());
        mvc.perform(delete(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,token)).andExpect(status().isOk());
    }

    @Test void requestEventsIncludeSubmissionReceiptAndExcludeOtherActorsAndInactiveAccounts() throws Exception {
        long id=createRequest();
        assertThat(eventCount(id,"REQUEST_CREATED")).isEqualTo(3);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("eventType","REQUEST_CREATED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].title").value(org.hamcrest.Matchers.containsString("Đã gửi yêu cầu thành công")))
                .andExpect(jsonPath("$.data[0].title").value(org.hamcrest.Matchers.containsString("PC-500")));
        assertThat(jdbc.queryForObject("select count(*) from notifications where user_id in (107,108)",Long.class)).isZero();
        assign(id);
        assertThat(eventCount(id,"REQUEST_ASSIGNED")).isEqualTo(3);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,tech).param("eventType","REQUEST_ASSIGNED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].title").value("Bạn được phân công sửa chữa · PC-500 · Computer · Chủ sở hữu: User"))
                .andExpect(jsonPath("$.data[0].content").value(org.hamcrest.Matchers.containsString("Chủ sở hữu: User")));
        assertThat(jdbc.queryForObject("select count(*) from notifications where request_id=? and event_type='REQUEST_ASSIGNED' and user_id=102",Long.class,id)).isZero();
        action(id,"accept",tech,null).andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select count(*) from notifications where request_id=? and event_type='REQUEST_ACCEPTED' and user_id=103",Long.class,id)).isZero();
        action(id,"reassign",admin,"{\"technicianId\":105}").andExpect(status().isOk());
        assertThat(eventCount(id,"REQUEST_REASSIGNED")).isEqualTo(4);
        assertThat(jdbc.queryForObject("select count(*) from notifications where request_id=? and event_type='REQUEST_REASSIGNED' and user_id in (103,105)",Long.class,id)).isEqualTo(2);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,tech).param("requestId",Long.toString(id)).param("eventType","REQUEST_REASSIGNED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
    }

    @Test void statusChangesNotifyUserAndAdminsAndUserReceivesCompletionReceipt() throws Exception {
        long id=createRequest();assign(id);
        action(id,"accept",tech,null).andExpect(status().isOk());
        for(String status:List.of("IN_PROGRESS","ON_HOLD","IN_PROGRESS")) {
            mvc.perform(patch(REQUESTS+"/"+id+"/status").header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                    .content("{\"status\":\""+status+"\"}")).andExpect(status().isOk());
        }
        assertThat(eventCount(id,"REQUEST_IN_PROGRESS")).isEqualTo(6);
        assertThat(eventCount(id,"REQUEST_ON_HOLD")).isEqualTo(3);
        action(id,"resolve",tech,"{\"actualCause\":\"Power supply\",\"resolution\":\"Replaced\"}").andExpect(status().isOk());
        for(String recipient:List.of(user,admin)) {
            mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,recipient).param("eventType","REQUEST_RESOLVED"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1))
                    .andExpect(jsonPath("$.data[0].title").value(org.hamcrest.Matchers.containsString("PC-500")));
        }
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("eventType","REQUEST_RESOLVED"))
                .andExpect(jsonPath("$.data[0].title").value(org.hamcrest.Matchers.containsString("chờ bạn xác nhận")));
        action(id,"confirm",user,null).andExpect(status().isOk());
        assertThat(eventCount(id,"REQUEST_COMPLETED")).isEqualTo(4);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("eventType","REQUEST_COMPLETED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
    }

    @Test void noOpUpdatesAndRejectedTransitionsDoNotCreateExtraNotifications() throws Exception {
        long id=createRequest();
        mvc.perform(put(REQUESTS+"/"+id).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Private issue\",\"description\":\"Private details\"}"))
                .andExpect(status().isOk());
        mvc.perform(patch(REQUESTS+"/"+id+"/priority").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"MEDIUM\"}")).andExpect(status().is4xxClientError());
        assertThat(eventCount(id,"REQUEST_UPDATED")).isZero(); assertThat(eventCount(id,"REQUEST_PRIORITY_CHANGED")).isZero();
        action(id,"confirm",user,null).andExpect(status().isConflict());
        assertThat(eventCount(id,"REQUEST_COMPLETED")).isZero();
        for(int attempt=0;attempt<2;attempt++) mvc.perform(patch(REQUESTS+"/"+id+"/priority").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"priority\":\"HIGH\"}")).andExpect(status().is4xxClientError());
        assertThat(eventCount(id,"REQUEST_PRIORITY_CHANGED")).isZero();
    }

    @Test void costNotificationsDoNotExposeFinancialDataToRequesterOrRepeatOnReviewRetry() throws Exception {
        long request=createRequest(); assign(request); action(request,"accept",tech,null).andExpect(status().isOk());
        String costBody="{\"costType\":\"LABOR\",\"description\":\"Confidential description\",\"amount\":987654.32}";
        long cost=idFrom(mvc.perform(post(REQUESTS+"/"+request+"/costs").header(HttpHeaders.AUTHORIZATION,tech)
                .contentType(MediaType.APPLICATION_JSON).content(costBody)).andExpect(status().isCreated()));
        assertThat(eventCount(request,"COST_SUBMITTED")).isEqualTo(2);
        mvc.perform(put("/api/v1/maintenance-costs/"+cost).header(HttpHeaders.AUTHORIZATION,tech).contentType(MediaType.APPLICATION_JSON)
                        .content(costBody)).andExpect(status().isOk());
        assertThat(eventCount(request,"COST_UPDATED")).isZero();
        mvc.perform(post("/api/v1/maintenance-costs/"+cost+"/approve").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"note\":\"Confidential review\"}")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/maintenance-costs/"+cost+"/approve").header(HttpHeaders.AUTHORIZATION,admin)).andExpect(status().isConflict());
        assertThat(eventCount(request,"COST_APPROVED")).isEqualTo(2);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param("eventType","COST_APPROVED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(0));
        String body=mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,tech).param("eventType","COST_APPROVED"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(body).doesNotContain("987654.32","Confidential description","Confidential review");
    }

    @Test void scheduledJobsNotifyAdminAndAssignedTechnicianOnlyOncePerOccurrence() throws Exception {
        var due=clock.instant().minus(1,ChronoUnit.HOURS).truncatedTo(ChronoUnit.MICROS);
        long schedule=idFrom(mvc.perform(post("/api/v1/maintenance-schedules").header(HttpHeaders.AUTHORIZATION,admin)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"equipmentId":500,"name":"Notification plan","preferredTechnicianId":103,
                         "intervalValue":1,"intervalUnit":"DAY","nextDueAt":"%s"}
                        """.formatted(due))).andExpect(status().isCreated()));
        assertThat(dispatcher.dispatch()).isEqualTo(1); assertThat(dispatcher.dispatch()).isZero();
        assertThat(jdbc.queryForObject("select count(*) from notifications where schedule_id=? and event_type='PREVENTIVE_REQUEST_CREATED'",Long.class,schedule)).isEqualTo(4);
        mvc.perform(post("/api/v1/maintenance-schedules/"+schedule+"/generate-request").header(HttpHeaders.AUTHORIZATION,admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"scheduledFor\":\""+due+"\"}"))
                .andExpect(status().isOk());
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,tech).param("scheduleId",Long.toString(schedule)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1));
        assertThat(jdbc.queryForObject("select count(*) from notifications where schedule_id=?",Long.class,schedule)).isEqualTo(4);
    }

    @ParameterizedTest @ValueSource(strings={"page=-1","size=0","size=101","unread=invalid","requestId=0","scheduleId=-1","eventType="})
    void invalidFiltersReturn400(String input) throws Exception {
        String[] parts=input.split("=",2);
        mvc.perform(get(PATH).header(HttpHeaders.AUTHORIZATION,user).param(parts[0],parts[1])).andExpect(status().isBadRequest());
    }
    @ParameterizedTest @ValueSource(strings={"0","-1","abc"})
    void invalidIdsReturn400(String id) throws Exception {
        mvc.perform(get(PATH+"/"+id).header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isBadRequest());
    }
    @Test void allEndpointsRequireAuthentication() throws Exception {
        for(var request:List.of(get(PATH),get(PATH+"/unread-count"),get(PATH+"/1"),patch(PATH+"/1/read"),patch(PATH+"/read-all"),delete(PATH+"/1"))) {
            mvc.perform(request).andExpect(status().isUnauthorized());
        }
    }
}
