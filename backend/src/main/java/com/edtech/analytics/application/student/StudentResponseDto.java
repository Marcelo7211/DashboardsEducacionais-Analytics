package com.edtech.analytics.application.student;

import com.edtech.analytics.domain.student.StudentStatus;
import java.time.LocalDateTime;

public record StudentResponseDto(
        Long id,
        String name,
        String email,
        Long courseId,
        String courseName,
        StudentStatus status,
        Integer progress,
        Double grade,
        Double attendance,
        Integer engagementScore,
        LocalDateTime lastLogin,
        String avatar
) {
}
