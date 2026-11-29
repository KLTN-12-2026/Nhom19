package com.example.device_maintenance_backend.service;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name="app.maintenance.scheduler.enabled",havingValue="true",matchIfMissing=true)
public class MaintenanceScheduleJob {
    private final MaintenanceScheduleDispatcher dispatcher;
    public MaintenanceScheduleJob(MaintenanceScheduleDispatcher dispatcher) { this.dispatcher=dispatcher; }

    @Scheduled(fixedDelayString="${app.maintenance.scheduler.fixed-delay-ms:60000}",
            initialDelayString="${app.maintenance.scheduler.initial-delay-ms:30000}")
    public void generateDueRequests() { dispatcher.dispatch(); }
}
