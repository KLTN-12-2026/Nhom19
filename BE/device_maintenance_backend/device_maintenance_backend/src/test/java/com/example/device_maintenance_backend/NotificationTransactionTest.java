package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.entity.AppNotification;
import com.example.device_maintenance_backend.repository.NotificationRepository;
import com.example.device_maintenance_backend.repository.UserRepository;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceRequestService;
import com.example.device_maintenance_backend.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.Clock;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class NotificationTransactionTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired PlatformTransactionManager transactions;
    @Autowired MaintenanceRequestService requests;
    @Autowired NotificationService notificationService;
    @Autowired NotificationRepository notifications;
    @Autowired UserRepository users;
    @Autowired Clock clock;

    @Test void rollingBackBusinessTransactionAlsoRollsBackNotifications() {
        try {
            seed();
            new TransactionTemplate(transactions).executeWithoutResult(transaction -> {
                requests.action(9500,MaintenanceRequestService.Action.ESCALATE,null,new MaintenanceActor(9501,MaintenanceActor.Role.USER));
                assertThat(jdbc.queryForObject("select count(*) from notifications where request_id=9500",Long.class)).isEqualTo(1);
                transaction.setRollbackOnly();
            });
            assertThat(jdbc.queryForObject("select status from maintenance_requests where id=9500",String.class)).isEqualTo("CREATED");
            assertThat(jdbc.queryForObject("select count(*) from notifications where request_id=9500",Long.class)).isZero();
            assertThat(jdbc.queryForObject("select count(*) from maintenance_status_history where request_id=9500",Long.class)).isZero();
        } finally { cleanup(); }
    }

    @Test void readAllRacingWithDeleteNeverRestoresDeletedNotificationsOrReadsFutureOnes() throws Exception {
        var executor=Executors.newFixedThreadPool(2);
        try {
            seed();
            long first=notice(),second=notice();
            var ready=new CountDownLatch(2); var start=new CountDownLatch(1);
            var reader=executor.submit(() -> {
                ready.countDown(); if (!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Workers did not start");
                return notificationService.readAll(9501);
            });
            var deleter=executor.submit(() -> {
                ready.countDown(); if (!start.await(5,TimeUnit.SECONDS)) throw new IllegalStateException("Workers did not start");
                notificationService.delete(first,9501); return true;
            });
            assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue(); start.countDown();
            assertThat(reader.get(15,TimeUnit.SECONDS)).isIn(1,2);
            assertThat(deleter.get(15,TimeUnit.SECONDS)).isTrue();
            assertThat(jdbc.queryForObject("select count(*) from notifications where id=? and deleted_at is not null",Long.class,first)).isEqualTo(1);
            assertThat(jdbc.queryForObject("select count(*) from notifications where id=? and read_at is not null",Long.class,second)).isEqualTo(1);
            assertThat(notificationService.unreadCount(9501)).isZero();
            notice();
            assertThat(notificationService.unreadCount(9501)).isEqualTo(1);
            assertThat(notificationService.readAll(9501)).isEqualTo(1);
            assertThat(notificationService.readAll(9501)).isZero();
        } finally {
            executor.shutdownNow(); executor.awaitTermination(5,TimeUnit.SECONDS); cleanup();
        }
    }

    private long notice() {
        return notifications.saveAndFlush(new AppNotification(users.getReferenceById(9501L),null,null,"REQUEST_UPDATED", "Update","Content",clock.instant())).getId();
    }
    private void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                + "(9501,'notification-user','unused','notification-user@example.com','User',1,true,false,0),"
                + "(9502,'notification-admin','unused','notification-admin@example.com','Admin',2,true,false,0),"
                + "(9503,'notification-tech','unused','notification-tech@example.com','Technician',3,true,true,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (9500,'Notification test',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status) values (9500,'NOTIFICATION-9500','Notification test',9500,'ACTIVE')");
        jdbc.update("update equipment set owner_id=(select min(user_id) from `user` where role_id=1) where owner_id is null");
        jdbc.update("insert into maintenance_requests (id,equipment_id,requester_id,request_type,title,description,status,created_at) "
                + "values (9500,9500,9501,'CORRECTIVE','Notification test','Details','CREATED',CURRENT_TIMESTAMP)");
    }
    private void cleanup() {
        jdbc.update("delete from notifications where request_id=9500 or user_id in (9501,9502,9503)");
        jdbc.update("delete from maintenance_status_history where request_id=9500");
        jdbc.update("delete from maintenance_requests where id=9500");
        jdbc.update("delete from equipment where id=9500");
        jdbc.update("delete from equipment_categories where id=9500");
        jdbc.update("delete from `user` where user_id in (9501,9502,9503)");
        jdbc.update("delete from role where role_id in (1,2,3)");
    }
}
