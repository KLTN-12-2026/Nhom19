package com.example.device_maintenance_backend;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import java.sql.DriverManager;
import static org.assertj.core.api.Assertions.assertThat;

class MaintenanceScheduleMigrationTest {
    @Test void migrationBackfillsAnchorsWithoutChangingExistingDueDates() throws Exception {
        try(var connection=DriverManager.getConnection("jdbc:h2:mem:schedule-migration;MODE=MySQL;DATABASE_TO_LOWER=TRUE","sa","")) {
            var jdbc=new JdbcTemplate(new SingleConnectionDataSource(connection,true));
            jdbc.execute("create table maintenance_schedules (id bigint primary key,next_due_at timestamp(6) not null)");
            jdbc.update("insert into maintenance_schedules (id,next_due_at) values (1,TIMESTAMP '2026-01-31 02:00:00'),(2,TIMESTAMP '2024-02-29 09:00:00')");
            new ResourceDatabasePopulator(new ClassPathResource("db/fixtures/schema/add_maintenance_schedule_recurrence_anchor.sql")).populate(connection);
            assertThat(jdbc.queryForObject("select count(*) from maintenance_schedules where anchor_due_at=next_due_at and occurrence_index=0 and version=0",Long.class)).isEqualTo(2);
        }
    }
}
