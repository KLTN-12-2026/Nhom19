package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.request.MaintenanceCommentRequestDTO;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceCommentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class MaintenanceCommentTransactionTest {
    @Autowired MaintenanceCommentService comments;
    @Autowired JdbcTemplate jdbc;
    @Autowired PlatformTransactionManager transactions;
    private final MaintenanceActor author=new MaintenanceActor(9701,MaintenanceActor.Role.USER);

    @BeforeEach void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(9701,'comment-user','unused','comment-user@example.com','User',1,true,false,0),"
                + "(9702,'comment-admin','unused','comment-admin@example.com','Admin',2,true,false,0),"
                + "(9703,'comment-tech','unused','comment-tech@example.com','Tech',3,true,true,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (9700,'Comment test',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values (9700,'COMMENT-9700','Comment test',9700,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        jdbc.update("insert into maintenance_requests (id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at) "
                + "values (9700,9700,9701,9703,'CORRECTIVE','Repair','Details','IN_PROGRESS',CURRENT_TIMESTAMP)");
    }
    @AfterEach void cleanup() {
        jdbc.update("delete from notifications where request_id=9700");
        jdbc.update("delete from maintenance_comments where request_id=9700");
        jdbc.update("delete from maintenance_status_history where request_id=9700");
        jdbc.update("delete from maintenance_requests where id=9700");
        jdbc.update("delete from equipment where id=9700");
        jdbc.update("delete from equipment_categories where id=9700");
        jdbc.update("delete from `user` where user_id in (9701,9702,9703)");
        jdbc.update("delete from role where role_id in (1,2,3)");
    }
    @Test void commentAuditAndNotificationsRollBackTogether() {
        new TransactionTemplate(transactions).executeWithoutResult(status -> {
            comments.create(9700,new MaintenanceCommentRequestDTO("Will roll back"),author);
            assertThat(jdbc.queryForObject("select count(*) from notifications where request_id=9700",Long.class)).isEqualTo(2);
            status.setRollbackOnly();
        });
        assertThat(jdbc.queryForObject("select count(*) from maintenance_comments where request_id=9700",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=9700",Long.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from notifications where request_id=9700",Long.class)).isZero();
    }
    @Test void simultaneousEditAndDeleteCannotRestoreDeletedComment() throws Exception {
        long id=comments.create(9700,new MaintenanceCommentRequestDTO("Original"),author).id();
        var ready=new CountDownLatch(2); var start=new CountDownLatch(1);
        var executor=Executors.newFixedThreadPool(2);
        try {
            var edit=executor.submit(() -> mutate(id,false,ready,start));
            var delete=executor.submit(() -> mutate(id,true,ready,start));
            assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue(); start.countDown();
            assertThat(edit.get(15,TimeUnit.SECONDS)).isIn(200,404);
            assertThat(delete.get(15,TimeUnit.SECONDS)).isEqualTo(200);
            assertThat(jdbc.queryForObject("select deleted_at is not null from maintenance_comments where id=?",Boolean.class,id)).isTrue();
            assertThat(comments.list(9700,0,20,author).getTotalElements()).isZero();
            assertThat(jdbc.queryForObject("select count(*) from notifications where request_id=9700 and event_type='COMMENT_DELETED'",Long.class)).isEqualTo(2);
            assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=9700 and note='Conversation comment deleted'",Long.class)).isEqualTo(1);
        } finally {
            executor.shutdownNow(); executor.awaitTermination(5,TimeUnit.SECONDS);
        }
    }
    private int mutate(long id,boolean delete,CountDownLatch ready,CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Workers did not start");
        try {
            if (delete) comments.delete(id,author); else comments.update(id,new MaintenanceCommentRequestDTO("Edited"),author);
            return 200;
        } catch(ResponseStatusException exception) { return exception.getStatusCode().value(); }
    }
}
