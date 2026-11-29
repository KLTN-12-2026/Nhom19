package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import com.example.device_maintenance_backend.service.TechnicianWorkloadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class DashboardIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenService tokens;
    @MockitoBean Clock maintenanceScheduleClock;
    private static final Instant NOW=Instant.parse("2026-11-29T10:00:00Z");
    private String admin,user,tech;
    @BeforeEach void seed(){
        when(maintenanceScheduleClock.instant()).thenReturn(NOW);
        when(maintenanceScheduleClock.withZone(any())).thenAnswer(invocation->Clock.fixed(NOW,invocation.getArgument(0)));
        jdbc.update("insert into role(role_id,description) values(1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user`(user_id,user_name,password,email,full_name,role_id,active,available,token_version) values"
                +"(101,'resident','unused','a@test.com','Resident A',1,true,false,0),"
                +"(102,'admin','unused','admin@test.com','Admin',2,true,false,0),"
                +"(103,'tech','unused','tech@test.com','Technician A',3,true,true,0),"
                +"(104,'other','unused','b@test.com','Resident B',1,true,false,0),"
                +"(105,'other-tech','unused','other-tech@test.com','Technician B',3,true,true,0)");
        jdbc.update("insert into equipment_categories(id,name,active) values(50,'Equipment',true)");
        jdbc.update("insert into equipment(id,code,name,category_id,status,owner_id) values"
                +"(500,'A-500','Resident A device',50,'ACTIVE',101),(501,'A-501','Resident A second',50,'UNDER_MAINTENANCE',101),"
                +"(502,'B-502','Private other device',50,'ACTIVE',104),(503,'DELETED','Deleted device',50,'ACTIVE',101)");
        jdbc.update("update equipment set deleted_at=CURRENT_TIMESTAMP where id=503");
        work(600,500,101L,103L,"CORRECTIVE","IN_PROGRESS","2026-11-22T18:00:00Z",null);
        work(601,502,104L,105L,"CORRECTIVE","COMPLETED","2026-11-29T01:00:00Z",NOW);
        work(602,500,null,103L,"PREVENTIVE","RESOLVED","2026-11-28T01:00:00Z",null);
        work(603,501,101L,103L,"CORRECTIVE","COMPLETED","2026-11-29T02:00:00Z",NOW);
        work(604,501,101L,null,"CORRECTIVE","PENDING","2026-11-28T03:00:00Z",null);
        jdbc.update("insert into maintenance_schedules(id,equipment_id,created_by,name,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version,preferred_technician_id) values(700,500,102,'Planned visit',6,'MONTH',?,?,0,'ACTIVE',?,?,0,103)",
                Instant.parse("2026-11-29T02:00:00Z"),Instant.parse("2026-11-29T02:00:00Z"),NOW,NOW);
        jdbc.update("insert into maintenance_costs(id,request_id,created_by,cost_type,description,amount,status,created_at,reviewed_at,reviewed_by) values"
                +"(800,600,103,'LABOR','Approved A',100,'APPROVED',?,?,102),"
                +"(801,601,105,'LABOR','Approved B',200,'APPROVED',?,?,102),"
                +"(802,600,103,'LABOR','Pending cost',999,'PENDING',?,null,null),"
                +"(803,600,103,'LABOR','Old approval',500,'APPROVED',?,?,102)",NOW,NOW,NOW,NOW,NOW,Instant.parse("2026-10-01T00:00:00Z"),Instant.parse("2026-10-01T00:00:00Z"));
        jdbc.update("insert into maintenance_feedback(id,request_id,user_id,technician_id,rating,created_at,updated_at) values(900,603,101,103,5,?,?),(901,601,104,105,1,?,?)",NOW,NOW,NOW,NOW);
        jdbc.update("insert into notifications(id,user_id,event_type,title,content,created_at) values(950,101,'REQUEST_RESOLVED','Activity A','A only',?),(951,104,'REQUEST_RESOLVED','Private B activity','B only',?)",NOW,NOW);
        admin=token(102,2);user=token(101,1);tech=token(103,3);
    }
    private void work(long id,long device,Long resident,Long technician,String type,String status,String created,Instant completed){
        jdbc.update("insert into maintenance_requests(id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at,updated_at,completed_at,work_date) values(?,?,?,?,?,?,?,?,?,?,?,?)",
                id,device,resident,technician,type,"Request "+id,"Details",status,Instant.parse(created),NOW,completed,technician==null ? null : LocalDate.of(2026,11,29));
    }
    private String token(long id,long role){return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@test.com",null,"Account",role));}
    @Test void administratorGetsLiveTotalsWithoutCostsAndVietnamWeekTrend() throws Exception {
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"))
                .andExpect(jsonPath("$.data.equipmentCount").value(3))
                .andExpect(jsonPath("$.data.equipmentStatusCounts.ACTIVE").value(2))
                .andExpect(jsonPath("$.data.requestStatusCounts.COMPLETED").value(2))
                .andExpect(jsonPath("$.data.approvedCostsThisMonth").doesNotExist())
                .andExpect(jsonPath("$.data.trends.length()").value(7))
                .andExpect(jsonPath("$.data.trends[0].created").value(1))
                .andExpect(jsonPath("$.data.completedThisWeek").value(2))
                .andExpect(jsonPath("$.data.upcoming").isEmpty());
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,admin).param("period","month"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.trends.length()").value(5));
    }
    @Test void residentTotalsAndFilteredRequestsNeverLeakOtherAccountsOrFinancialData() throws Exception {
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,user).param("userId","104").param("roleId","2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.equipmentCount").value(2))
                .andExpect(jsonPath("$.data.requestStatusCounts.COMPLETED").value(1))
                .andExpect(jsonPath("$.data.requestStatusCounts.RESOLVED").value(1))
                .andExpect(jsonPath("$.data.recentRequests.length()").value(4))
                .andExpect(jsonPath("$.data.approvedCostsThisMonth").doesNotExist())
                .andExpect(jsonPath("$.data.activities[0].title").value("Activity A"))
                .andExpect(content().string(not(containsString("Private other"))))
                .andExpect(content().string(not(containsString("Private B activity"))));
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,user).param("status","RESOLVED"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.recentRequests.length()").value(1))
                .andExpect(jsonPath("$.data.recentRequests[0].id").value(602))
                .andExpect(jsonPath("$.data.recentRequests[0].requesterId").value(101))
                .andExpect(jsonPath("$.data.requestStatusCounts.PENDING").value(1));
    }
    @Test void technicianSeesOnlyAssignedWorkOwnRatingsAndRealCapacity() throws Exception {
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,tech))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.available").value(true))
                .andExpect(jsonPath("$.data.equipmentStatusCounts").isEmpty())
                .andExpect(jsonPath("$.data.requestStatusCounts.PENDING").value(0))
                .andExpect(jsonPath("$.data.recentRequests.length()").value(3))
                .andExpect(jsonPath("$.data.todayJobs.length()").value(2))
                .andExpect(jsonPath("$.data.dailyCapacity.used").value(3))
                .andExpect(jsonPath("$.data.dailyCapacity.remaining").value(1))
                .andExpect(jsonPath("$.data.averageRating").value(5))
                .andExpect(jsonPath("$.data.ratingCount").value(1))
                .andExpect(jsonPath("$.data.completedThisWeek").value(1))
                .andExpect(jsonPath("$.data.approvedCostsThisMonth").doesNotExist())
                .andExpect(content().string(not(containsString("Request 601"))));
    }
    @Test void emptyDatabaseReturnsZeroAndNullRatingWithoutSampleFallback() throws Exception {
        
        for(String table:new String[]{"notifications","maintenance_feedback","maintenance_costs","maintenance_schedules","maintenance_requests","equipment"})jdbc.update("delete from "+table);
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,tech))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.averageRating").value(nullValue()))
                .andExpect(jsonPath("$.data.dailyCapacity.used").value(0))
                .andExpect(jsonPath("$.data.recentRequests").isEmpty())
                .andExpect(jsonPath("$.data.trends[*].created",everyItem(is(0))));
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.equipmentCount").value(0))
                .andExpect(jsonPath("$.data.approvedCostsThisMonth").doesNotExist());
    }
    @Test void technicianDashboardUsesExactAverageOfDetailedCriteria() throws Exception {
        jdbc.update("update maintenance_feedback set quality_rating=5,timeliness_rating=4,attitude_rating=5,expertise_rating=4 where id=900");
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,tech))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.averageRating").value(4.5));
    }
    @Test void authenticationAndFiltersAreValidated() throws Exception {
        mvc.perform(get("/api/v1/dashboard")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,user).param("period","year")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/dashboard").header(HttpHeaders.AUTHORIZATION,user).param("status","INVALID")).andExpect(status().isBadRequest());
    }
}
