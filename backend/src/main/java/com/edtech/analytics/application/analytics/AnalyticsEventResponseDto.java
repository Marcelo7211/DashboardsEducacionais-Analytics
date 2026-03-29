package com.edtech.analytics.application.analytics;

import java.time.LocalDateTime;

public record AnalyticsEventResponseDto(
        Long id,
        Long studentId,
        String studentName,
        String eventType,
        String description,
        LocalDateTime eventDate
) {
}
