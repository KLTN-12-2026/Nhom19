package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.dto.request.CompleteRepairRequestDTO;
import com.example.device_maintenance_backend.repository.MaintenanceFeedbackRepository;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceFeedbackService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class RepairCompletionTransactionTest {
    @Autowired JdbcTemplate jdbc;
    @Autowired MaintenanceFeedbackService feedback;
    @MockitoSpyBean MaintenanceFeedbackRepository repository;

    @BeforeEach void seed() {
        jdbc.update("insert into role (role_id,description) values (1,'User'),(2,'Admin'),(3,'Technician')");
        jdbc.update("insert into `user` (user_id,user_name,password,email,full_name,role_id,active,available,token_version) values "
                +"(9901,'completion-user','unused','completion-user@example.com','User',1,true,false,0),"
                +"(9902,'completion-admin','unused','completion-admin@example.com','Admin',2,true,false,0),"
                +"(9903,'completion-tech','unused','completion-tech@example.com','Tech',3,true,true,0)");
        jdbc.update("insert into equipment_categories (id,name,active) values (9900,'Completion test',true)");
        jdbc.update("insert into equipment (id,code,name,category_id,status,owner_id) values (9900,'COMPLETE-9900','Device',9900,'UNDER_MAINTENANCE',9901)");
        jdbc.update("insert into maintenance_requests (id,equipment_id,requester_id,technician_id,request_type,title,description,status,created_at) values (9900,9900,9901,9903,'CORRECTIVE','Repair','Details','RESOLVED',CURRENT_TIMESTAMP)");
    }
    @AfterEach void cleanup() {
        for(String table:new String[]{"notifications","maintenance_feedback","maintenance_status_history"})jdbc.update("delete from "+table+" where request_id=9900");
        jdbc.update("delete from maintenance_requests where id=9900");
        jdbc.update("delete from equipment where id=9900");
        jdbc.update("delete from equipment_categories where id=9900");
        jdbc.update("delete from `user` where user_id in (9901,9902,9903)");
        jdbc.update("delete from role where role_id in (1,2,3)");
    }
    @Test void failedFeedbackSaveRollsBackCompletionHistoryAndNotifications() {
        doThrow(new DataIntegrityViolationException("Simulated write failure")).when(repository).saveAndFlush(any());
        assertThatThrownBy(()->feedback.complete(9900,new CompleteRepairRequestDTO(5,4,5,4,"Thanks"),
                new MaintenanceActor(9901,MaintenanceActor.Role.USER))).isInstanceOf(DataIntegrityViolationException.class);
        assertThat(jdbc.queryForObject("select status from maintenance_requests where id=9900",String.class)).isEqualTo("RESOLVED");
        assertThat(jdbc.queryForObject("select completed_at from maintenance_requests where id=9900",java.sql.Timestamp.class)).isNull();
        for(String table:new String[]{"notifications","maintenance_feedback","maintenance_status_history"})
            assertThat(jdbc.queryForObject("select count(*) from "+table+" where request_id=9900",Long.class)).isZero();
    }
}
