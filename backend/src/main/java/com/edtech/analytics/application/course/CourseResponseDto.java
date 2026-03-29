package com.edtech.analytics.application.course;

public record CourseResponseDto(
        Long id,
        String name,
        String instructor,
        Integer totalStudents,
        Double completionRate,
        Double dropoutRate,
        Double averageGrade
) {
}
