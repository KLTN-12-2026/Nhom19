package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.entity.DeviceStatus;
import com.example.device_maintenance_backend.entity.MaintenanceSchedule;
import com.example.device_maintenance_backend.repository.MaintenanceScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.time.Clock;

@Service
public class MaintenanceScheduleDispatcher {
    private static final Logger log=LoggerFactory.getLogger(MaintenanceScheduleDispatcher.class);
    private final MaintenanceScheduleRepository schedules;
    private final MaintenanceScheduleService generation;
    private final Clock clock;
    private final int batchSize;

    public MaintenanceScheduleDispatcher(MaintenanceScheduleRepository schedules,MaintenanceScheduleService generation,
            Clock maintenanceScheduleClock,@Value("${app.maintenance.scheduler.batch-size:100}") int batchSize) {
        if (batchSize<1 || batchSize>1000) throw new IllegalArgumentException("Scheduler batch size must be 1 to 1000");
        this.schedules=schedules; this.generation=generation; this.clock=maintenanceScheduleClock; this.batchSize=batchSize;
    }

    public int dispatch() {
        var cutoff=clock.instant();
        var ids=schedules.findDueIds(MaintenanceSchedule.Status.ACTIVE,cutoff,DeviceStatus.RETIRED,PageRequest.of(0,batchSize));
        int created=0;
        for(Long id:ids) {
            try {
                // Each call enters its own transaction, isolating a broken plan from other plans.
                if (generation.generateDue(id,cutoff)) created++;
            } catch(Exception exception) {
                log.error("Cannot generate preventive maintenance for schedule {}",id,exception);
            }
        }
        return created;
    }
}
