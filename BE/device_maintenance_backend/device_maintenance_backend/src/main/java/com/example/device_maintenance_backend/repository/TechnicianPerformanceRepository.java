package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.dto.response.TechnicianPerformanceResponseDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;

@Repository
public class TechnicianPerformanceRepository {
    private final JdbcTemplate jdbc;
    public TechnicianPerformanceRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    public TechnicianPerformanceResponseDTO performance(long technicianId,Instant from,Instant to) {
        // Current assignee and request creation time define the cohort. Elapsed repair time includes holds.
        String sql="""
                SELECT COUNT(*) AS total_tasks,
                  COALESCE(SUM(CASE WHEN r.status='COMPLETED' THEN 1 ELSE 0 END),0) AS completed_tasks,
                  COALESCE(SUM(CASE WHEN r.status IN ('RESOLVED','COMPLETED') THEN 1 ELSE 0 END),0) AS resolved_tasks,
                  COALESCE(SUM(CASE WHEN r.status='CANCELLED' THEN 1 ELSE 0 END),0) AS cancelled_tasks,
                  COALESCE(SUM(CASE WHEN EXISTS(SELECT 1 FROM maintenance_status_history h
                    WHERE h.request_id=r.id AND h.new_status='REOPENED') THEN 1 ELSE 0 END),0) AS reopened_requests,
                  COALESCE(SUM(CASE WHEN r.status IN ('RESOLVED','COMPLETED') AND r.started_at IS NOT NULL
                    AND r.resolved_at>=r.started_at THEN 1 ELSE 0 END),0) AS timed_repairs,
                  AVG(CASE WHEN r.status IN ('RESOLVED','COMPLETED') AND r.started_at IS NOT NULL
                    AND r.resolved_at>=r.started_at THEN TIMESTAMPDIFF(MICROSECOND,r.started_at,r.resolved_at)/1000000.0
                    ELSE NULL END) AS average_repair_seconds
                FROM maintenance_requests r WHERE r.technician_id=?
                """;
        var args=new ArrayList<Object>(); args.add(technicianId);
        // DATETIME columns hold UTC wall times; bind LocalDateTime to avoid the JDBC host timezone shifting bounds.
        if (from!=null) { sql+=" AND r.created_at>=?"; args.add(LocalDateTime.ofInstant(from,ZoneOffset.UTC)); }
        if (to!=null) { sql+=" AND r.created_at<?"; args.add(LocalDateTime.ofInstant(to,ZoneOffset.UTC)); }
        return jdbc.queryForObject(sql,(rs,row) -> {
            long total=rs.getLong("total_tasks"),completed=rs.getLong("completed_tasks");
            double average=rs.getDouble("average_repair_seconds");
            Double averageSeconds=rs.wasNull() ? null : Math.round(average*1000.0)/1000.0;
            return new TechnicianPerformanceResponseDTO(technicianId,from,to,total,completed,rs.getLong("resolved_tasks"),
                    rs.getLong("cancelled_tasks"),rs.getLong("reopened_requests"),total==0 ? 0.0 : Math.round(completed*10000.0/total)/100.0,
                    rs.getLong("timed_repairs"),averageSeconds);
        },args.toArray());
    }
}
