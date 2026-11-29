package com.example.device_maintenance_backend;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import java.sql.DriverManager;
import static org.assertj.core.api.Assertions.*;

class MaintenanceFeedbackMigrationTest {
    @Test void criteriaMigrationPreservesLegacyFeedbackWithoutInventingDetailedScores() throws Exception {
        try(var connection=DriverManager.getConnection("jdbc:h2:mem:feedback-criteria-migration;MODE=MySQL;DATABASE_TO_LOWER=TRUE","sa","")) {
            var jdbc=new JdbcTemplate(new SingleConnectionDataSource(connection,true));
            jdbc.execute("create table maintenance_feedback (id bigint primary key,rating tinyint not null,comment text)");
            jdbc.update("insert into maintenance_feedback values (1,4,'Existing review')");
            new ResourceDatabasePopulator(new ClassPathResource("db/migration/V5__repair_feedback_criteria.sql")).populate(connection);
            assertThat(jdbc.queryForObject("select rating from maintenance_feedback where id=1",Integer.class)).isEqualTo(4);
            for(String field:new String[]{"quality_rating","timeliness_rating","attitude_rating","expertise_rating"})
                assertThat(jdbc.queryForObject("select "+field+" from maintenance_feedback where id=1",Integer.class)).isNull();
            assertThat(jdbc.queryForObject("select comment from maintenance_feedback where id=1",String.class)).isEqualTo("Existing review");
        }
    }
    @Test void migrationBackfillsExistingFeedbackAndKeepsUnknownTechniciansNullable() throws Exception {
        try(var connection=DriverManager.getConnection("jdbc:h2:mem:feedback-migration;MODE=MySQL;DATABASE_TO_LOWER=TRUE","sa","")) {
            var jdbc=new JdbcTemplate(new SingleConnectionDataSource(connection,true));
            jdbc.execute("create table `user` (user_id bigint primary key)");
            jdbc.execute("create table maintenance_requests (id bigint primary key,technician_id bigint)");
            jdbc.execute("create table maintenance_feedback (id bigint primary key,request_id bigint unique,created_at timestamp)");
            jdbc.update("insert into `user` values (3)");
            jdbc.update("insert into maintenance_requests values (1,3),(2,null)");
            jdbc.update("insert into maintenance_feedback values (1,1,CURRENT_TIMESTAMP),(2,2,CURRENT_TIMESTAMP)");
            new ResourceDatabasePopulator(new ClassPathResource("db/fixtures/schema/snapshot_feedback_technician.sql")).populate(connection);
            assertThat(jdbc.queryForObject("select technician_id from maintenance_feedback where id=1",Long.class)).isEqualTo(3L);
            assertThat(jdbc.queryForObject("select technician_id from maintenance_feedback where id=2",Long.class)).isNull();
            jdbc.update("update maintenance_requests set technician_id=null where id=1");
            assertThat(jdbc.queryForObject("select technician_id from maintenance_feedback where id=1",Long.class)).isEqualTo(3L);
            assertThatThrownBy(() -> jdbc.update("update maintenance_feedback set technician_id=999 where id=1"))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }
}
