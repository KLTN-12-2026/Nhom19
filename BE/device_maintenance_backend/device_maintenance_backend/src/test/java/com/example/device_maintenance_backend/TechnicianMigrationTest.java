package com.example.device_maintenance_backend;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import java.sql.DriverManager;
import static org.assertj.core.api.Assertions.*;

class TechnicianMigrationTest {
    @Test void migrationReferencesExistingTablesAndEnforcesUniqueValidSpecializations() throws Exception {
        try(var connection=DriverManager.getConnection("jdbc:h2:mem:technician-migration;MODE=MySQL;DATABASE_TO_LOWER=TRUE","sa","")) {
            var jdbc=new JdbcTemplate(new SingleConnectionDataSource(connection,true));
            jdbc.execute("create table `user` (user_id bigint primary key)");
            jdbc.execute("create table equipment_categories (id bigint primary key)");
            jdbc.update("insert into `user` (user_id) values (3)");
            jdbc.update("insert into equipment_categories (id) values (50)");
            new ResourceDatabasePopulator(new ClassPathResource("db/fixtures/schema/create_technician_specializations.sql")).populate(connection);
            jdbc.update("insert into technician_specializations (technician_id,category_id) values (3,50)");
            assertThatThrownBy(() -> jdbc.update("insert into technician_specializations (technician_id,category_id) values (3,50)"))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThatThrownBy(() -> jdbc.update("insert into technician_specializations (technician_id,category_id) values (999,50)"))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThatThrownBy(() -> jdbc.update("insert into technician_specializations (technician_id,category_id) values (3,999)"))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThat(jdbc.queryForObject("select count(*) from technician_specializations",Long.class)).isEqualTo(1);
        }
    }
}
