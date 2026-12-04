package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.entity.MaintenanceSchedule.IntervalUnit;
import java.time.*;
import java.time.temporal.ChronoUnit;

public final class ScheduleRecurrence {
    private ScheduleRecurrence() { }
    public static Instant at(Instant anchor,long index,int value,IntervalUnit unit) {
        if (index<0 || value<=0) throw new IllegalArgumentException("Invalid recurrence");
        long amount=Math.multiplyExact(index,(long)value);
        var date=anchor.atZone(ZoneOffset.UTC).plus(amount,chrono(unit));
        if (date.getYear()<1 || date.getYear()>9999) throw new DateTimeException("Date is outside database range");
        return date.toInstant();
    }
    public static long firstIndexAtOrAfter(Instant anchor,long minimum,int value,IntervalUnit unit,Instant from) {
        if (!at(anchor,minimum,value,unit).isBefore(from)) return minimum;
        long estimate=chrono(unit).between(anchor.atZone(ZoneOffset.UTC),from.atZone(ZoneOffset.UTC))/value;
        long index=Math.max(minimum,estimate);
        while (at(anchor,index,value,unit).isBefore(from)) index=Math.addExact(index,1);
        return index;
    }
    private static ChronoUnit chrono(IntervalUnit unit) {
        return switch(unit) { case DAY -> ChronoUnit.DAYS; case WEEK -> ChronoUnit.WEEKS;
            case MONTH -> ChronoUnit.MONTHS; case YEAR -> ChronoUnit.YEARS; };
    }
}
