package com.edtech.analytics.application.student;

import com.edtech.analytics.domain.student.StudentStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentRequestDto(
        @NotBlank @Size(min = 3, max = 120) String name,
        @NotBlank @Email @Size(max = 150) String email,
        @NotNull Long courseId,
        @NotNull StudentStatus status,
        @NotNull @Min(0) @Max(100) Integer progress,
        @NotNull @Min(0) @Max(10) Double grade,
        @NotNull @Min(0) @Max(100) Double attendance,
        @NotNull @Min(0) @Max(100) Integer engagementScore,
        String avatar
) {
}
