package com.example.device_maintenance_backend;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import java.sql.DriverManager;
import static org.assertj.core.api.Assertions.assertThat;

class LocationMigrationTest {
    @Test
    void migrationCreatesStructureWithoutInsertingLocationData() throws Exception {
        try (var connection=DriverManager.getConnection("jdbc:h2:mem:location-migration;MODE=MySQL;DATABASE_TO_LOWER=TRUE","sa","")) {
            var jdbc=new JdbcTemplate(new SingleConnectionDataSource(connection,true));
            jdbc.execute("create table equipment (id bigint primary key, location varchar(255), deleted_at timestamp null)");
            jdbc.update("insert into equipment (id,location,deleted_at) values "
                    + "(1,'Floor 1',null),(2,' Floor 1 ',null),(3,'Old room',CURRENT_TIMESTAMP),"
                    + "(4,null,null),(5,'   ',null)");
            new ResourceDatabasePopulator(new ClassPathResource("db/fixtures/schema/create_locations_and_link_equipment.sql"))
                    .populate(connection);
            assertThat(jdbc.queryForObject("select count(*) from locations",Long.class)).isZero();
            Long first=jdbc.queryForObject("select location_id from equipment where id=1",Long.class);
            assertThat(first).isNull();
            assertThat(jdbc.queryForObject("select location_id from equipment where id=3",Long.class)).isNull();
            assertThat(jdbc.queryForObject("select location from equipment where id=2",String.class)).isEqualTo(" Floor 1 ");
            assertThat(jdbc.queryForObject("select count(*) from equipment where location_id is null",Long.class)).isEqualTo(5);
        }
    }
}
