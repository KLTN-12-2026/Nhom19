package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.request.*;
import com.example.device_maintenance_backend.entity.MaintenanceSchedule.IntervalUnit;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.ChecklistTemplateService;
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
class ChecklistSnapshotConcurrencyTest {
    @Autowired ChecklistTemplateService templates;
    @Autowired MaintenanceScheduleService schedules;
    @Autowired JdbcTemplate jdbc;
    @Autowired Clock clock;

    @Test void concurrentTemplateReplacementCannotMixSnapshotVersions() throws Exception {
        var executor=Executors.newFixedThreadPool(2);
        try {
            jdbc.update("insert into role (role_id,description) values (2,'Admin')");
            jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                    + "(9302,'snapshot-admin','unused','snapshot@example.com','Admin',2,true,false,0)");
            jdbc.update("insert into equipment_categories (id,name,active) values (9300,'Snapshot test',true)");
            jdbc.update("insert into equipment (id,code,name,category_id,status) values (9300,'SNAPSHOT-9300','Snapshot test',9300,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
            var actor=new MaintenanceActor(9302,MaintenanceActor.Role.ADMIN);
            var original=new ChecklistTemplateRequestDTO(9300L,"Original",true,List.of(
                    new ChecklistTemplateItemRequestDTO("Old A",1,true),new ChecklistTemplateItemRequestDTO("Old B",2,true)));
            long templateId=templates.create(original,actor).id();
            var due=clock.instant().minus(1,ChronoUnit.HOURS).truncatedTo(ChronoUnit.MICROS);
            long scheduleId=schedules.create(new MaintenanceScheduleRequestDTO(9300L,templateId,null,"Snapshot schedule",null,
                    1,IntervalUnit.DAY,due),actor).id();
            var replacement=new ChecklistTemplateRequestDTO(9300L,"Replacement",true,List.of(
                    new ChecklistTemplateItemRequestDTO("New A",1,true),new ChecklistTemplateItemRequestDTO("New B",2,true)));
            var ready=new CountDownLatch(2);
            var start=new CountDownLatch(1);
            var writer=executor.submit(() -> {
                ready.countDown();
                if (!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Workers did not start");
                return templates.update(templateId,replacement,actor);
            });
            var generator=executor.submit(() -> {
                ready.countDown();
                if (!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Workers did not start");
                return schedules.generate(scheduleId,new GenerateScheduleRequestDTO(due),actor);
            });
            assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue(); start.countDown();
            writer.get(15,TimeUnit.SECONDS);
            long requestId=generator.get(15,TimeUnit.SECONDS).request().id();
            var snapshot=jdbc.queryForList("select instruction from maintenance_checklist_items where request_id=? order by sort_order",String.class,requestId);
            assertThat(snapshot).isIn(List.of("Old A","Old B"),List.of("New A","New B"));
            assertThat(jdbc.queryForList("select instruction from checklist_template_items where template_id=? order by sort_order",String.class,templateId))
                    .containsExactly("New A","New B");
        } finally {
            executor.shutdownNow(); executor.awaitTermination(5,TimeUnit.SECONDS);
            jdbc.update("delete from notifications where request_id in (select id from maintenance_requests where equipment_id=9300)");
            jdbc.update("delete from maintenance_checklist_items where request_id in (select id from maintenance_requests where equipment_id=9300)");
            jdbc.update("delete from maintenance_status_history where request_id in (select id from maintenance_requests where equipment_id=9300)");
            jdbc.update("delete from maintenance_requests where equipment_id=9300");
            jdbc.update("delete from maintenance_schedules where equipment_id=9300");
            jdbc.update("delete from checklist_template_items where template_id in (select id from checklist_templates where category_id=9300)");
            jdbc.update("delete from checklist_templates where category_id=9300");
            jdbc.update("delete from equipment where id=9300");
            jdbc.update("delete from equipment_categories where id=9300");
            jdbc.update("delete from `user` where user_id=9302");
            jdbc.update("delete from role where role_id=2");
        }
    }
}
