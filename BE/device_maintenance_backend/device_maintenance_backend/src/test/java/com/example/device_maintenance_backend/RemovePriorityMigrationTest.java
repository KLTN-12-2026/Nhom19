package com.example.device_maintenance_backend;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import java.sql.DriverManager;
import static org.assertj.core.api.Assertions.*;

class RemovePriorityMigrationTest {
    @Test void removesPriorityWithoutChangingRequestOrCreationTime() throws Exception {
        try(var connection=DriverManager.getConnection("jdbc:h2:mem:remove-priority;MODE=MySQL;DATABASE_TO_LOWER=TRUE","sa","")) {
            var jdbc=new JdbcTemplate(new SingleConnectionDataSource(connection,true));
            jdbc.execute("create table maintenance_requests (id bigint primary key,title varchar(200),status varchar(20),priority varchar(20),created_at timestamp)");
            // Unlike MySQL, H2 cannot drop a column referenced by a multi-column index.
            // Test V18's column removal here; the post-V18 index is covered below.
            jdbc.update("insert into maintenance_requests values (19,'Existing request','PENDING','HIGH',TIMESTAMP '2026-01-01 00:00:00')");
            var before=jdbc.queryForMap("select id,title,status,created_at from maintenance_requests where id=19");
            new ResourceDatabasePopulator(new ClassPathResource("db/fixtures/schema/remove_maintenance_request_priority.sql")).populate(connection);
            assertThat(jdbc.queryForMap("select * from maintenance_requests where id=19")).isEqualTo(before);
            assertThatThrownBy(()->jdbc.queryForObject("select priority from maintenance_requests",String.class)).isInstanceOf(org.springframework.dao.DataAccessException.class);
        }
    }

    @Test void appliedV18ChecksumIsPreserved() throws Exception {
        var resource=new ClassPathResource("db/fixtures/schema/remove_maintenance_request_priority.sql");
        var checksum=new java.util.zip.CRC32();
        for(String line:resource.getContentAsString(java.nio.charset.StandardCharsets.UTF_8).split("\\R")) {
            checksum.update(line.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        assertThat((int)checksum.getValue()).isEqualTo(-704828149);
    }

    @Test void v19AddsFifoIndexesWithoutChangingExistingRequests() throws Exception {
        try(var connection=DriverManager.getConnection("jdbc:h2:mem:fifo-indexes;MODE=MySQL;DATABASE_TO_LOWER=TRUE","sa","")) {
            var jdbc=new JdbcTemplate(new SingleConnectionDataSource(connection,true));
            jdbc.execute("create table maintenance_requests (id bigint primary key,title varchar(200),status varchar(20),created_at timestamp)");
            jdbc.execute("create index status on maintenance_requests(status,created_at)");
            jdbc.update("insert into maintenance_requests values (19,'Existing request','PENDING',TIMESTAMP '2026-01-01 00:00:00')");
            var before=jdbc.queryForMap("select * from maintenance_requests where id=19");
            new ResourceDatabasePopulator(new ClassPathResource("db/fixtures/schema/index_maintenance_request_fifo.sql")).populate(connection);
            assertThat(jdbc.queryForMap("select * from maintenance_requests where id=19")).isEqualTo(before);
            var indexes=jdbc.queryForList("select index_name from information_schema.indexes where table_name='maintenance_requests'",String.class);
            assertThat(indexes).contains("idx_maintenance_request_fifo","idx_maintenance_request_status_fifo").doesNotContain("status");
        }
    }
}
