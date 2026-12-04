package com.example.device_maintenance_backend.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import java.time.Clock;

@Configuration(proxyBeanMethods=false)
public class MaintenanceSchedulingConfiguration {
    @Bean public Clock maintenanceScheduleClock() { return Clock.systemUTC(); }

    @Configuration(proxyBeanMethods=false)
    @EnableScheduling
    @ConditionalOnProperty(name="app.maintenance.scheduler.enabled",havingValue="true",matchIfMissing=true)
    static class Enabled { }
}
