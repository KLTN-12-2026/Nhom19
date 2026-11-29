package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.request.GenerateScheduleRequestDTO;
import com.example.device_maintenance_backend.dto.request.MaintenanceScheduleRequestDTO;
import com.example.device_maintenance_backend.entity.MaintenanceSchedule.IntervalUnit;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceScheduleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class MaintenanceScheduleConcurrencyTest {
    @Autowired MaintenanceScheduleService schedules;
    @Autowired JdbcTemplate jdbc;
    @Autowired Clock clock;

    @Test void concurrentGenerationCreatesOneRequestAndAdvancesOnlyOnce() throws Exception {
        var executor=Executors.newFixedThreadPool(2);
        try {
            jdbc.update("insert into role (role_id,description) values (2,'Admin')");
            jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                    + "(9102,'schedule-admin','unused','schedule-admin@example.com','Admin',2,true,false,0)");
            jdbc.update("insert into equipment_categories (id,name,active) values (9100,'Schedule test',true)");
            jdbc.update("insert into equipment (id,code,name,category_id,status) values (9100,'SCHEDULE-9100','Schedule test',9100,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
            var actor=new MaintenanceActor(9102,MaintenanceActor.Role.ADMIN);
            var due=clock.instant().minus(2,ChronoUnit.HOURS).truncatedTo(ChronoUnit.MICROS);
            long id=schedules.create(new MaintenanceScheduleRequestDTO(9100L,null,null,"Concurrent schedule",null,
                    1,IntervalUnit.DAY,due),actor).id();
            var ready=new CountDownLatch(2);
            var start=new CountDownLatch(1);
            Callable<MaintenanceScheduleService.Generation> task=() -> {
                ready.countDown();
                if (!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Workers did not start");
                return schedules.generate(id,new GenerateScheduleRequestDTO(due),actor);
            };
            var first=executor.submit(task);
            var second=executor.submit(task);
            assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue(); start.countDown();
            var results=List.of(first.get(15,TimeUnit.SECONDS),second.get(15,TimeUnit.SECONDS));
            assertThat(results.stream().filter(MaintenanceScheduleService.Generation::created).count()).isEqualTo(1);
            assertThat(results.get(0).request().id()).isEqualTo(results.get(1).request().id());
            assertThat(jdbc.queryForObject("select count(*) from maintenance_requests where schedule_id=?",Long.class,id)).isEqualTo(1);
            assertThat(jdbc.queryForObject("select occurrence_index from maintenance_schedules where id=?",Long.class,id)).isEqualTo(1);
            assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=?",Long.class,results.get(0).request().id())).isEqualTo(1);
        } finally {
            executor.shutdownNow(); executor.awaitTermination(5,TimeUnit.SECONDS);
            jdbc.update("delete from notifications where request_id in (select id from maintenance_requests where equipment_id=9100)");
            jdbc.update("delete from maintenance_status_history where request_id in (select id from maintenance_requests where equipment_id=9100)");
            jdbc.update("delete from maintenance_requests where equipment_id=9100");
            jdbc.update("delete from maintenance_schedules where equipment_id=9100");
            jdbc.update("delete from equipment where id=9100");
            jdbc.update("delete from equipment_categories where id=9100");
            jdbc.update("delete from `user` where user_id=9102");
            jdbc.update("delete from role where role_id=2");
        }
    }
}
