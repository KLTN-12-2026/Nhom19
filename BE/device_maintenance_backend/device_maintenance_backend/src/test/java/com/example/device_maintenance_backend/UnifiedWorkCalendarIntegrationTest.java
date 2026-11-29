package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.security.AccessTokenService;
import com.example.device_maintenance_backend.service.TechnicianWorkloadService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test") @Transactional
class UnifiedWorkCalendarIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired AccessTokenService tokens;
    @Autowired TechnicianWorkloadService workload;
    private String user,other,admin,tech;
    private LocalDate today;
    private static final String REQUESTS="/api/v1/maintenance-requests";
    private static final String CALENDAR="/api/v1/maintenance-schedules/calendar";
    @BeforeEach void seed(){
        jdbc.update("insert into role(role_id,description) values(1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user`(user_id,user_name,password,email,full_name,role_id,active,available,token_version) values"
                +"(101,'resident','unused','resident@test.com','Resident A',1,true,false,0),"
                +"(102,'admin','unused','admin@test.com','Admin',2,true,false,0),"
                +"(103,'tech','unused','tech@test.com','Technician A',3,true,true,0),"
                +"(104,'other','unused','other@test.com','Resident B',1,true,false,0),"
                +"(105,'tech-b','unused','tech-b@test.com','Technician B',3,true,true,0)");
        jdbc.update("insert into equipment_categories(id,name,active) values(50,'Appliances',true)");
        jdbc.update("insert into equipment(id,code,name,category_id,status,owner_id) values"
                +"(500,'AC-A','Air conditioner',50,'ACTIVE',101),(501,'TV-A','Television',50,'ACTIVE',101),(502,'AC-B','Other AC',50,'ACTIVE',104)");
        user=token(101,1);admin=token(102,2);tech=token(103,3);other=token(104,1);today=workload.today();
    }
    private String token(long id,long role){return "Bearer "+tokens.issue(new UserResponseDTO(id,"account","account@test.com",null,"Account",role));}
    private void plan(long id,long equipment,long technician,LocalDate day){
        Instant due=day.atTime(9,0).atZone(TechnicianWorkloadService.ZONE).toInstant();
        jdbc.update("insert into maintenance_schedules(id,equipment_id,created_by,name,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version,preferred_technician_id) values(?,?,102,'Six-month plan',6,'MONTH',?,?,0,'ACTIVE',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,0,?)",id,equipment,due,due,technician);
    }
    private void work(long id,long equipment,long requester,Long technician,String type,String status,LocalDate day){
        jdbc.update("insert into maintenance_requests(id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at,work_date) values(?,?,?,?,?,'Work','Work details',?,CURRENT_TIMESTAMP,?)",id,equipment,requester,technician,type,status,day);
    }
    private void assign(long id,LocalDate day,int expected) throws Exception {
        mvc.perform(post(REQUESTS+"/"+id+"/assign").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"technicianId\":103,\"workDate\":\""+day+"\"}")).andExpect(status().is(expected));
    }
    @Test void addingEquipmentCreatesSixMonthPlanAndCalendarIsPersonal() throws Exception {
        String body=mvc.perform(post("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"NEW-AC\",\"name\":\"New AC\",\"ownerId\":101,\"categoryId\":50,\"technicianId\":103}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id=((Number)JsonPath.read(body,"$.data.id")).longValue();
        assertThat(jdbc.queryForObject("select interval_value from maintenance_schedules where equipment_id=?",Integer.class,id)).isEqualTo(6);
        assertThat(jdbc.queryForObject("select interval_unit from maintenance_schedules where equipment_id=?",String.class,id)).isEqualTo("MONTH");
        Instant due=jdbc.queryForObject("select next_due_at from maintenance_schedules where equipment_id=?",java.sql.Timestamp.class,id).toInstant();
        assertThat(due.atZone(TechnicianWorkloadService.ZONE).toLocalDate()).isEqualTo(today.plusMonths(6));
        for(String recipient:List.of(user,tech))mvc.perform(get(CALENDAR).header(HttpHeaders.AUTHORIZATION,recipient)
                .param("from",due.minusSeconds(1).toString()).param("to",due.plusSeconds(1).toString())).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
        mvc.perform(get(CALENDAR).header(HttpHeaders.AUTHORIZATION,other).param("from",due.minusSeconds(1).toString()).param("to",due.plusSeconds(1).toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        mvc.perform(get(CALENDAR).header(HttpHeaders.AUTHORIZATION,admin).param("from",due.minusSeconds(1).toString()).param("to",due.plusSeconds(1).toString())).andExpect(status().isForbidden());
    }
    @Test void maintenanceDayBlocksAllOwnedEquipmentAndRemainsBlockedAfterGeneration() throws Exception {
        plan(700,500,103,today);
        for(long equipment:List.of(500L,501L))mvc.perform(post(REQUESTS).header(HttpHeaders.AUTHORIZATION,user).contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":"+equipment+",\"title\":\"Repair\",\"description\":\"Broken\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Hôm nay là lịch bảo trì")));
        mvc.perform(post(REQUESTS).header(HttpHeaders.AUTHORIZATION,other).contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":502,\"title\":\"Repair\",\"description\":\"Broken\"}")).andExpect(status().isCreated());
        Instant due=today.atTime(9,0).atZone(TechnicianWorkloadService.ZONE).toInstant();
        mvc.perform(post("/api/v1/maintenance-schedules/700/generate-request").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"scheduledFor\":\""+due+"\"}")).andExpect(status().isCreated());
        mvc.perform(get(REQUESTS+"/creation-availability").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk()).andExpect(jsonPath("$.data.allowed").value(false));
    }
    @Test void fourthSlotCountsBothTypesAndCompletionFreesOneButResolvedStillCounts() throws Exception {
        work(600,500,101,103L,"PREVENTIVE","RESOLVED",today);
        for(int i=1;i<=3;i++)work(600+i,501,101,103L,i==1 ? "PREVENTIVE" : "CORRECTIVE","ASSIGNED",today);
        work(610,501,101,null,"CORRECTIVE","PENDING",null);work(611,501,101,null,"CORRECTIVE","PENDING",null);
        assertThat(workload.capacity(103,today,null,null).used()).isEqualTo(4);
        assign(610,today,409);
        mvc.perform(post(REQUESTS+"/610/accept").header(HttpHeaders.AUTHORIZATION,tech)).andExpect(status().isConflict());
        mvc.perform(post(REQUESTS+"/600/confirm").header(HttpHeaders.AUTHORIZATION,user)).andExpect(status().isOk());
        assign(610,today,200);assign(611,today.plusDays(1),200);
        assertThat(workload.capacity(103,today,null,null).used()).isEqualTo(4);
        assertThat(workload.capacity(103,today.plusDays(1),null,null).used()).isEqualTo(1);
    }
    @Test void plannedMaintenanceReservesCapacityBeforeItIsGenerated() throws Exception {
        plan(700,500,103,today);
        for(int i=0;i<3;i++)work(600+i,501,101,103L,"CORRECTIVE","ASSIGNED",today);
        work(610,501,101,null,"CORRECTIVE","PENDING",null);
        assertThat(workload.capacity(103,today,null,null).used()).isEqualTo(4);
        assign(610,today,409);
        assertThat(workload.capacity(103,today,null,null).used()).isEqualTo(4);
    }
    @Test void combinedCalendarHidesOtherResidentsAndOtherTechniciansWork() throws Exception {
        plan(700,500,103,today.plusDays(1));plan(701,502,105,today.plusDays(1));
        work(600,501,101,103L,"CORRECTIVE","ASSIGNED",today);
        work(601,502,104,103L,"CORRECTIVE","ASSIGNED",today);
        Instant from=today.atStartOfDay(TechnicianWorkloadService.ZONE).toInstant(),to=today.plusDays(2).atStartOfDay(TechnicianWorkloadService.ZONE).toInstant();
        mvc.perform(get(CALENDAR).header(HttpHeaders.AUTHORIZATION,user).param("from",from.toString()).param("to",to.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(2));
        mvc.perform(get(CALENDAR).header(HttpHeaders.AUTHORIZATION,tech).param("from",from.toString()).param("to",to.toString()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(3));
        mvc.perform(get(CALENDAR).header(HttpHeaders.AUTHORIZATION,user).param("from",from.toString()).param("to",to.toString()).param("equipmentId","502"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
    }
    @Test void manualPlansAndNewEquipmentCannotOverbookAFutureMaintenanceDay() throws Exception {
        LocalDate day=today.plusMonths(6);
        for(int i=0;i<4;i++)plan(700+i,500,103,day);
        Instant due=day.atTime(9,0).atZone(TechnicianWorkloadService.ZONE).toInstant();
        mvc.perform(post("/api/v1/maintenance-schedules").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":501,\"name\":\"Another plan\",\"intervalValue\":6,\"intervalUnit\":\"MONTH\",\"nextDueAt\":\""+due+"\",\"preferredTechnicianId\":103}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/devices").header(HttpHeaders.AUTHORIZATION,admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"NO-SLOT\",\"name\":\"AC\",\"ownerId\":101,\"categoryId\":50,\"technicianId\":103}"))
                .andExpect(status().isConflict());
    }
}
