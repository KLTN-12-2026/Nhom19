package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.request.MaintenanceFeedbackRequestDTO;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceFeedbackService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class MaintenanceFeedbackConcurrencyTest {
    @Autowired MaintenanceFeedbackService feedbacks;
    @Autowired JdbcTemplate jdbc;

    @Test void concurrentSubmissionsCreateOneFeedbackAndOneSetOfNotifications() throws Exception {
        var executor=Executors.newFixedThreadPool(2);
        try {
            jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
            jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                    + "(9601,'feedback-user','unused','feedback-user@example.com','User',1,true,false,0),"
                    + "(9602,'feedback-admin','unused','feedback-admin@example.com','Admin',2,true,false,0),"
                    + "(9603,'feedback-tech','unused','feedback-tech@example.com','Tech',3,true,true,0)");
            jdbc.update("insert into equipment_categories (id,name,active) values (9600,'Feedback test',true)");
            jdbc.update("insert into equipment (id,code,name,category_id,status) values (9600,'FEEDBACK-9600','Feedback test',9600,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
            jdbc.update("insert into maintenance_requests (id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at) "
                    + "values (9600,9600,9601,9603,'CORRECTIVE','Completed repair','Details','COMPLETED',CURRENT_TIMESTAMP)");
            var ready=new CountDownLatch(2); var start=new CountDownLatch(1);
            var first=executor.submit(() -> submit(5,ready,start));
            var second=executor.submit(() -> submit(4,ready,start));
            assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue(); start.countDown();
            assertThat(List.of(first.get(15,TimeUnit.SECONDS),second.get(15,TimeUnit.SECONDS))).containsExactlyInAnyOrder(201,409);
            assertThat(jdbc.queryForObject("select count(*) from maintenance_feedback where request_id=9600",Long.class)).isEqualTo(1);
            assertThat(jdbc.queryForObject("select rating from maintenance_feedback where request_id=9600",Integer.class)).isIn(4,5);
            assertThat(jdbc.queryForObject("select count(*) from notifications where request_id=9600",Long.class)).isEqualTo(2);
            assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=9600",Long.class)).isEqualTo(1);
        } finally {
            executor.shutdownNow(); executor.awaitTermination(5,TimeUnit.SECONDS);
            jdbc.update("delete from notifications where request_id=9600");
            jdbc.update("delete from maintenance_feedback where request_id=9600");
            jdbc.update("delete from maintenance_status_history where request_id=9600");
            jdbc.update("delete from maintenance_requests where id=9600");
            jdbc.update("delete from equipment where id=9600");
            jdbc.update("delete from equipment_categories where id=9600");
            jdbc.update("delete from `user` where user_id in (9601,9602,9603)");
            jdbc.update("delete from role where role_id in (1,2,3)");
        }
    }
    private int submit(int rating,CountDownLatch ready,CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Workers did not start");
        try {
            feedbacks.create(9600,new MaintenanceFeedbackRequestDTO(rating,"Repaired"),new MaintenanceActor(9601,MaintenanceActor.Role.USER));
            return 201;
        } catch(ResponseStatusException exception) { return exception.getStatusCode().value(); }
    }
}
