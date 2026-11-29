package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.request.MaintenanceCostRequestDTO;
import com.example.device_maintenance_backend.entity.MaintenanceCost.CostType;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceCostService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class MaintenanceCostConcurrencyTest {
    @Autowired MaintenanceCostService costs;
    @Autowired JdbcTemplate jdbc;

    @Test void competingApprovalAndRejectionCannotOverwriteOneAnother() throws Exception {
        var executor=Executors.newFixedThreadPool(2);
        try {
            jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
            jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                    + "(9401,'cost-user','unused','cost-user@example.com','User',1,true,false,0),"
                    + "(9402,'cost-admin-a','unused','cost-admin-a@example.com','Admin A',2,true,false,0),"
                    + "(9403,'cost-tech','unused','cost-tech@example.com','Technician',3,true,true,0),"
                    + "(9404,'cost-admin-b','unused','cost-admin-b@example.com','Admin B',2,true,false,0)");
            jdbc.update("insert into equipment_categories (id,name,active) values (9400,'Cost test',true)");
            jdbc.update("insert into equipment (id,code,name,category_id,status) values (9400,'COST-9400','Cost test',9400,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
            jdbc.update("insert into maintenance_requests (id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at) "
                    + "values (9400,9400,9401,9403,'CORRECTIVE','Cost race','Details','ACCEPTED',CURRENT_TIMESTAMP)");
            var technician=new MaintenanceActor(9403,MaintenanceActor.Role.TECHNICIAN);
            long id=costs.create(9400,new MaintenanceCostRequestDTO(CostType.LABOR,"Concurrent review",new BigDecimal("100.00")),technician).id();
            var ready=new CountDownLatch(2); var start=new CountDownLatch(1);
            var approval=executor.submit(() -> review(id,true,9402,ready,start));
            var rejection=executor.submit(() -> review(id,false,9404,ready,start));
            assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue(); start.countDown();
            var results=List.of(approval.get(15,TimeUnit.SECONDS),rejection.get(15,TimeUnit.SECONDS));
            assertThat(results).containsExactlyInAnyOrder(200,409);
            String status=jdbc.queryForObject("select status from maintenance_costs where id=?",String.class,id);
            assertThat(status).isIn("APPROVED","REJECTED");
            assertThat(jdbc.queryForObject("select reviewed_by from maintenance_costs where id=?",Long.class,id))
                    .isEqualTo(status.equals("APPROVED") ? 9402L : 9404L);
            assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=9400",Long.class)).isEqualTo(2);
            assertThat(jdbc.queryForObject("select amount from maintenance_costs where id=?",BigDecimal.class,id)).isEqualByComparingTo("100.00");
        } finally {
            executor.shutdownNow(); executor.awaitTermination(5,TimeUnit.SECONDS);
            jdbc.update("delete from notifications where request_id=9400");
            jdbc.update("delete from maintenance_costs where request_id=9400");
            jdbc.update("delete from maintenance_status_history where request_id=9400");
            jdbc.update("delete from maintenance_requests where id=9400");
            jdbc.update("delete from equipment where id=9400");
            jdbc.update("delete from equipment_categories where id=9400");
            jdbc.update("delete from `user` where user_id in (9401,9402,9403,9404)");
            jdbc.update("delete from role where role_id in (1,2,3)");
        }
    }
    private int review(long id,boolean approve,long actorId,CountDownLatch ready,CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Workers did not start");
        try {
            var actor=new MaintenanceActor(actorId,MaintenanceActor.Role.ADMIN);
            if (approve) costs.approve(id,"Approved",actor); else costs.reject(id,"Rejected",actor);
            return 200;
        } catch(ResponseStatusException exception) { return exception.getStatusCode().value(); }
    }
}
