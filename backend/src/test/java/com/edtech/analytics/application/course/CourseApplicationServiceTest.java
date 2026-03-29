package com.edtech.analytics.application.course;

import com.edtech.analytics.domain.course.Course;
import com.edtech.analytics.domain.course.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseApplicationServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseApplicationService service;

    @Test
    void shouldReturnCourses() {
        Course course = new Course();
        course.setId(1L);
        course.setName("Java");
        course.setInstructor("Instrutor");
        course.setTotalStudents(10);
        course.setCompletionRate(80.0);
        course.setDropoutRate(5.0);
        course.setAverageGrade(8.2);

        when(courseRepository.findAll()).thenReturn(List.of(course));

        List<CourseResponseDto> result = service.findAll();

        assertEquals(1, result.size());
        assertEquals("Java", result.getFirst().name());
    }
}
