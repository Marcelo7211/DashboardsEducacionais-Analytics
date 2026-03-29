package com.edtech.analytics.application.analytics;

import com.edtech.analytics.domain.analytics.AnalyticsEvent;
import com.edtech.analytics.domain.analytics.AnalyticsEventRepository;
import com.edtech.analytics.domain.course.CourseRepository;
import com.edtech.analytics.domain.student.Student;
import com.edtech.analytics.domain.student.StudentRepository;
import com.edtech.analytics.domain.student.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
// import com.edtech.analytics.domain.analytics.AnalyticsEvent;

@Service
public class AnalyticsApplicationService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final AnalyticsEventRepository analyticsEventRepository;

    public AnalyticsApplicationService(StudentRepository studentRepository,
                                       CourseRepository courseRepository,
                                       AnalyticsEventRepository analyticsEventRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.analyticsEventRepository = analyticsEventRepository;
    }

    public List<DashboardMetricDto> dashboardMetrics() {
        List<Student> students = studentRepository.findAll(null, null, null, Pageable.unpaged()).getContent();
        int totalStudents = students.size();
        long activeStudents = students.stream().filter(s -> s.getStatus() == StudentStatus.ATIVO).count();
        long graduatedStudents = students.stream().filter(s -> s.getStatus() == StudentStatus.FORMADO).count();
        long evadedStudents = students.stream().filter(s -> s.getStatus() == StudentStatus.EVADIDO).count();

        double avgEngagement = totalStudents == 0 ? 0 : students.stream().mapToInt(Student::getEngagementScore).average().orElse(0);
        double retentionRate = totalStudents == 0 ? 0 : ((double) (totalStudents - evadedStudents) / totalStudents) * 100;
        double completionRate = totalStudents == 0 ? 0 : ((double) graduatedStudents / totalStudents) * 100;

        return List.of(
                new DashboardMetricDto("taxaRetencao", String.format("%.0f%%", retentionRate)),
                new DashboardMetricDto("engajamentoMedio", String.format("%.0f/100", avgEngagement)),
                new DashboardMetricDto("taxaConclusao", String.format("%.0f%%", completionRate)),
                new DashboardMetricDto("alunosAtivos", String.valueOf(activeStudents)),
                new DashboardMetricDto("totalCursos", String.valueOf(courseRepository.findAll().size()))
        );
    }

    public Page<AnalyticsEventResponseDto> findEvents(Pageable pageable) {
        return analyticsEventRepository.findAll(pageable).map(this::toDto);
    }

    private AnalyticsEventResponseDto toDto(AnalyticsEvent event) {
        return new AnalyticsEventResponseDto(
                event.getId(),
                event.getStudent().getId(),
                event.getStudent().getName(),
                event.getEventType(),
                event.getDescription(),
                event.getEventDate()
        );
    }
}
