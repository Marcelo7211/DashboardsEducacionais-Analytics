package com.edtech.analytics.application.course;

import com.edtech.analytics.domain.course.Course;
import com.edtech.analytics.domain.course.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseApplicationService {

    private final CourseRepository courseRepository;

    public CourseApplicationService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<CourseResponseDto> findAll() {
        return courseRepository.findAll().stream().map(this::toDto).toList();
    }

    private CourseResponseDto toDto(Course course) {
        return new CourseResponseDto(
                course.getId(),
                course.getName(),
                course.getInstructor(),
                course.getTotalStudents(),
                course.getCompletionRate(),
                course.getDropoutRate(),
                course.getAverageGrade()
        );
    }
}
