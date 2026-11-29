package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.request.AssignMaintenanceRequestDTO;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class DailyWorkloadConcurrencyTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired MaintenanceRequestService requests;
    @Autowired TechnicianWorkloadService workload;
    @Test void twoConcurrentAssignmentsCannotClaimTheLastSlotTogether() throws Exception {
        var pool=Executors.newFixedThreadPool(2);
        try {
            jdbc.update("insert into role(role_id,description) values(1,'User'),(2,'Admin'),(3,'Technician')");
            jdbc.update("insert into `user`(user_id,user_name,password,email,full_name,role_id,active,available,token_version) values"
                    +"(9801,'owner-cap','unused','owner-cap@test.com','Owner',1,true,false,0),"
                    +"(9802,'admin-cap','unused','admin-cap@test.com','Admin',2,true,false,0),"
                    +"(9803,'tech-cap','unused','tech-cap@test.com','Tech',3,true,true,0)");
            jdbc.update("insert into equipment_categories(id,name,active) values(9800,'Capacity test',true)");
            jdbc.update("insert into equipment(id,code,name,category_id,status,owner_id) values(9800,'CAP-9800','Capacity device',9800,'ACTIVE',9801)");
            LocalDate date=workload.today();
            for(int i=0;i<5;i++)jdbc.update("insert into maintenance_requests(id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at,work_date) values(?,9800,9801,?,'CORRECTIVE','Capacity job','Details',?,CURRENT_TIMESTAMP,?)",
                    9800+i,i<3 ? 9803L : null,i<3 ? "ASSIGNED" : "PENDING",i<3 ? date : null);
            var ready=new CountDownLatch(2);var start=new CountDownLatch(1);
            assertThat(workload.capacity(9803,date,null,null).used()).isEqualTo(3);
            var first=pool.submit(()->assign(9803,date,ready,start));var second=pool.submit(()->assign(9804,date,ready,start));
            assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue();start.countDown();
            assertThat(java.util.List.of(first.get(15,TimeUnit.SECONDS),second.get(15,TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200,409);
            assertThat(workload.capacity(9803,date,null,null).used()).isEqualTo(4);
        } finally {
            pool.shutdownNow();pool.awaitTermination(5,TimeUnit.SECONDS);
            jdbc.update("delete from notifications where request_id between 9800 and 9804");
            jdbc.update("delete from maintenance_status_history where request_id between 9800 and 9804");
            jdbc.update("delete from maintenance_requests where id between 9800 and 9804");
            jdbc.update("delete from equipment where id=9800");jdbc.update("delete from equipment_categories where id=9800");
            jdbc.update("delete from `user` where user_id in(9801,9802,9803)");jdbc.update("delete from role where role_id in(1,2,3)");
        }
    }
    private int assign(long id,LocalDate date,CountDownLatch ready,CountDownLatch start) throws Exception {
        ready.countDown();if(!start.await(5,TimeUnit.SECONDS))throw new IllegalStateException("Workers not ready");
        try {
            requests.assign(id,new AssignMaintenanceRequestDTO(9803L,null,date),false,new MaintenanceActor(9802,MaintenanceActor.Role.ADMIN));
            return 200;
        }catch(ResponseStatusException failure){return failure.getStatusCode().value();}
    }
}
