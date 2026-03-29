package com.edtech.analytics.application.analytics;

import com.edtech.analytics.domain.analytics.AnalyticsEvent;
import com.edtech.analytics.domain.analytics.AnalyticsEventRepository;
import com.edtech.analytics.domain.course.Course;
import com.edtech.analytics.domain.course.CourseRepository;
import com.edtech.analytics.domain.student.Student;
import com.edtech.analytics.domain.student.StudentRepository;
import com.edtech.analytics.domain.student.StudentStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsApplicationServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private AnalyticsEventRepository analyticsEventRepository;

    @InjectMocks
    private AnalyticsApplicationService service;

    @Test
    void shouldReturnDashboardMetrics() {
        Course course = new Course();
        course.setId(1L);
        Student s1 = buildStudent(1L, StudentStatus.ATIVO, 90, course);
        Student s2 = buildStudent(2L, StudentStatus.FORMADO, 80, course);
        Student s3 = buildStudent(3L, StudentStatus.EVADIDO, 70, course);

        when(studentRepository.findAll(any(), any(), any(), any())).thenReturn(new PageImpl<>(List.of(s1, s2, s3)));
        when(courseRepository.findAll()).thenReturn(List.of(course));

        List<DashboardMetricDto> metrics = service.dashboardMetrics();

        assertEquals(5, metrics.size());
        assertEquals("alunosAtivos", metrics.get(3).label());
        assertEquals("1", metrics.get(3).value());
    }

    @Test
    void shouldReturnEventsPage() {
        Course course = new Course();
        course.setId(1L);
        Student student = buildStudent(1L, StudentStatus.ATIVO, 90, course);
        AnalyticsEvent event = new AnalyticsEvent();
        event.setId(10L);
        event.setStudent(student);
        event.setEventType("LOGIN");
        event.setDescription("Evento");
        event.setEventDate(LocalDateTime.now());
        when(analyticsEventRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(event)));

        var page = service.findEvents(Pageable.ofSize(10));

        assertEquals(1, page.getTotalElements());
        assertEquals("LOGIN", page.getContent().getFirst().eventType());
    }

    private Student buildStudent(Long id, StudentStatus status, int engagement, Course course) {
        Student student = new Student();
        student.setId(id);
        student.setName("Aluno");
        student.setEmail("aluno" + id + "@mail.com");
        student.setStatus(status);
        student.setEngagementScore(engagement);
        student.setCourse(course);
        student.setProgress(50);
        student.setGrade(7.0);
        student.setAttendance(85.0);
        student.setLastLogin(LocalDateTime.now());
        return student;
    }
}
