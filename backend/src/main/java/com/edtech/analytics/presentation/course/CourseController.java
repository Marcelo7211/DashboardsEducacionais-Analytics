package com.edtech.analytics.presentation.course;

import com.edtech.analytics.application.course.CourseApplicationService;
import com.edtech.analytics.application.course.CourseResponseDto;
import com.edtech.analytics.presentation.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    private final CourseApplicationService courseApplicationService;

    public CourseController(CourseApplicationService courseApplicationService) {
        this.courseApplicationService = courseApplicationService;
    }

    @GetMapping
    public ApiResponse<List<CourseResponseDto>> findAll() {
        return ApiResponse.ok(courseApplicationService.findAll());
    }
}
