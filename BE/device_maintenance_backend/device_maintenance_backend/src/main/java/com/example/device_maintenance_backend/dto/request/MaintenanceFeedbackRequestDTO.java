package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;

public record MaintenanceFeedbackRequestDTO(
        @NotNull @Min(1) @Max(5) Integer rating,
        @Size(max=5000) String comment,
        @Valid Criteria criteria) {
    public MaintenanceFeedbackRequestDTO(Integer rating,String comment) { this(rating,comment,null); }
    public record Criteria(@NotNull @Min(1) @Max(5) Integer quality,
            @NotNull @Min(1) @Max(5) Integer timeliness,
            @NotNull @Min(1) @Max(5) Integer attitude,
            @NotNull @Min(1) @Max(5) Integer expertise) {
        public java.util.Map<String,Integer> values() {
            return java.util.Map.of("quality",quality,"timeliness",timeliness,"attitude",attitude,"expertise",expertise);
        }
    }
    public int effectiveRating() {
        return criteria==null ? rating : Math.round((criteria.quality()+criteria.timeliness()+criteria.attitude()+criteria.expertise())/4f);
    }
}
