package com.example.device_maintenance_backend;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import java.sql.DriverManager;
import static org.assertj.core.api.Assertions.*;

class EquipmentOwnershipMigrationTest {
    @Test void migrationPreservesExistingDevicesWithoutGuessingOwners() throws Exception {
        try(var connection=DriverManager.getConnection("jdbc:h2:mem:equipment-owner-migration;MODE=MySQL;DATABASE_TO_LOWER=TRUE","sa","")) {
            var jdbc=new JdbcTemplate(new SingleConnectionDataSource(connection,true));
            jdbc.execute("create table `user` (user_id bigint primary key)");
            jdbc.execute("create table equipment (id bigint primary key, name varchar(200))");
            jdbc.update("insert into `user` values (1)");jdbc.update("insert into equipment values (19,'Existing appliance')");
            new ResourceDatabasePopulator(new ClassPathResource("db/fixtures/schema/add_equipment_owner.sql")).populate(connection);
            assertThat(jdbc.queryForObject("select name from equipment where id=19",String.class)).isEqualTo("Existing appliance");
            assertThat(jdbc.queryForObject("select owner_id from equipment where id=19",Long.class)).isNull();
            assertThatThrownBy(()->jdbc.update("update equipment set owner_id=999 where id=19")).isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
            jdbc.update("update equipment set owner_id=1 where id=19");
            assertThat(jdbc.queryForObject("select owner_id from equipment where id=19",Long.class)).isEqualTo(1L);
        }
    }
}
