package com.vitagroup.dq.domain.valueobjects;

import java.time.LocalDateTime;

/**
 * Immutable value object representing a time period for analysis.
 */
public record TimeWindow(
    LocalDateTime start,
    LocalDateTime end,
    String granularity
) {
    public TimeWindow {
        if (start == null) {
            throw new IllegalArgumentException("Start time cannot be null");
        }
        if (end == null) {
            throw new IllegalArgumentException("End time cannot be null");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start time must be before or equal to end time");
        }
        if (granularity == null || granularity.isBlank()) {
            throw new IllegalArgumentException("Granularity cannot be null or blank");
        }
        
        // Validate granularity
        String normalizedGranularity = granularity.toLowerCase();
        if (!normalizedGranularity.matches("hours?|days?|weeks?|months?|years?")) {
            throw new IllegalArgumentException(
                "Invalid granularity: " + granularity + ". Must be one of: hour(s), day(s), week(s), month(s), year(s)"
            );
        }
    }
    
    /**
     * Normalized granularity (singular form, lowercase)
     */
    public String getNormalizedGranularity() {
        return granularity.toLowerCase().replaceAll("s$", "");
    }
}
