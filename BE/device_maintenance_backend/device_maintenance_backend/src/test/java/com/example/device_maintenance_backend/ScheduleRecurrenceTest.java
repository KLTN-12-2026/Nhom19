package com.example.device_maintenance_backend;

import com.example.device_maintenance_backend.entity.MaintenanceSchedule.IntervalUnit;
import com.example.device_maintenance_backend.service.ScheduleRecurrence;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.assertj.core.api.Assertions.assertThat;

class ScheduleRecurrenceTest {
    @Test void monthEndAndLeapYearAreAnchoredToTheOriginalDate() {
        Instant month=Instant.parse("2026-01-31T02:00:00Z");
        assertThat(ScheduleRecurrence.at(month,1,1,IntervalUnit.MONTH)).isEqualTo(Instant.parse("2026-02-28T02:00:00Z"));
        assertThat(ScheduleRecurrence.at(month,2,1,IntervalUnit.MONTH)).isEqualTo(Instant.parse("2026-03-31T02:00:00Z"));
        Instant leap=Instant.parse("2024-02-29T02:00:00Z");
        assertThat(ScheduleRecurrence.at(leap,1,1,IntervalUnit.YEAR)).isEqualTo(Instant.parse("2025-02-28T02:00:00Z"));
        assertThat(ScheduleRecurrence.at(leap,4,1,IntervalUnit.YEAR)).isEqualTo(Instant.parse("2028-02-29T02:00:00Z"));
    }
    @Test void calendarFastForwardsOldPlansAndPreservesTimeOfDay() {
        Instant anchor=Instant.parse("2000-01-31T02:00:00Z");
        long index=ScheduleRecurrence.firstIndexAtOrAfter(anchor,0,1,IntervalUnit.MONTH,Instant.parse("2026-02-01T00:00:00Z"));
        assertThat(ScheduleRecurrence.at(anchor,index,1,IntervalUnit.MONTH)).isEqualTo(Instant.parse("2026-02-28T02:00:00Z"));
        assertThat(ScheduleRecurrence.at(anchor,1,2,IntervalUnit.WEEK)).isEqualTo(Instant.parse("2000-02-14T02:00:00Z"));
    }
}
