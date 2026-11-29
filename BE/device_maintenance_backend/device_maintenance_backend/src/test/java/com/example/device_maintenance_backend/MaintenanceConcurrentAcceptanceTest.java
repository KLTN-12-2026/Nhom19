package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.request.CreateMaintenanceRequestDTO;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.security.MaintenanceActor.Role;
import com.example.device_maintenance_backend.service.MaintenanceRequestService;
import com.example.device_maintenance_backend.service.MaintenanceRequestService.Action;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MaintenanceConcurrentAcceptanceTest {
    @Autowired MaintenanceRequestService requests;
    @Autowired JdbcTemplate jdbc;

    @Test
    void twoIndependentTransactionsCannotClaimTheSameRequest() throws Exception {
        // Committed fixtures are required so both worker transactions can see them.
        var executor=Executors.newFixedThreadPool(2);
        try {
            jdbc.update("insert into role (role_id,description) values (1,'User'),(3,'Technician')");
            jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                    + "(9001,'claim-user','unused','claim-user@example.com','User',1,true,false,0),"
                    + "(9003,'claim-tech-a','unused','claim-a@example.com','Technician A',3,true,true,0),"
                    + "(9004,'claim-tech-b','unused','claim-b@example.com','Technician B',3,true,true,0)");
            jdbc.update("insert into equipment_categories (id,name,active) values (9000,'Concurrency test',true)");
            jdbc.update("insert into equipment (id,code,name,category_id,status) values (9000,'CONCURRENT-9000','Concurrency test',9000,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
            var owner=new MaintenanceActor(9001,Role.USER);
            long id=requests.create(new CreateMaintenanceRequestDTO(9000L,"Concurrent claim","Issue details"),owner).id();
            requests.action(id,Action.ESCALATE,null,owner);
            var ready=new CountDownLatch(2);
            var start=new CountDownLatch(1);
            var first=executor.submit(() -> claim(id,9003,ready,start));
            var second=executor.submit(() -> claim(id,9004,ready,start));
            assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue();
            start.countDown();
            List<Integer> outcomes=List.of(first.get(15,TimeUnit.SECONDS),second.get(15,TimeUnit.SECONDS));
            assertThat(outcomes.stream().filter(code -> code==200).count()).isEqualTo(1);
            assertThat(outcomes.stream().filter(code -> code==403 || code==409).count()).isEqualTo(1);
            assertThat(jdbc.queryForObject("select technician_id from maintenance_requests where id=?",Long.class,id)).isIn(9003L,9004L);
            assertThat(jdbc.queryForObject("select status from maintenance_requests where id=?",String.class,id)).isEqualTo("ACCEPTED");
            assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=?",Long.class,id)).isEqualTo(3);
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(5,TimeUnit.SECONDS);
            jdbc.update("delete from notifications where request_id in (select id from maintenance_requests where equipment_id=9000)");
            jdbc.update("delete from maintenance_status_history where request_id in (select id from maintenance_requests where equipment_id=9000)");
            jdbc.update("delete from maintenance_requests where equipment_id=9000");
            jdbc.update("delete from equipment where id=9000");
            jdbc.update("delete from equipment_categories where id=9000");
            jdbc.update("delete from `user` where user_id in (9001,9003,9004)");
            jdbc.update("delete from role where role_id in (1,3)");
        }
    }

    private int claim(long id,long technician,CountDownLatch ready,CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Workers did not start");
        try {
            requests.action(id,Action.ACCEPT,null,new MaintenanceActor(technician,Role.TECHNICIAN));
            return HttpStatus.OK.value();
        } catch(AccessDeniedException exception) {
            return HttpStatus.FORBIDDEN.value();
        } catch(ResponseStatusException exception) {
            return exception.getStatusCode().value();
        }
    }
}
