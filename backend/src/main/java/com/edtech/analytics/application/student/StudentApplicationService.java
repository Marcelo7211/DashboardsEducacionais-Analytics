package com.edtech.analytics.application.student;

import com.edtech.analytics.application.common.ConflictException;
import com.edtech.analytics.application.common.ResourceNotFoundException;
import com.edtech.analytics.domain.course.Course;
import com.edtech.analytics.domain.course.CourseRepository;
import com.edtech.analytics.domain.student.Student;
import com.edtech.analytics.domain.student.StudentRepository;
import com.edtech.analytics.domain.student.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class StudentApplicationService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public StudentApplicationService(StudentRepository studentRepository, CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public Page<StudentResponseDto> findAll(String search, StudentStatus status, Long courseId, Pageable pageable) {
        return studentRepository.findAll(search, status, courseId, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public StudentResponseDto findById(Long id) {
        Student student = studentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));
        return toDto(student);
    }

    public StudentResponseDto create(StudentRequestDto request) {
        studentRepository.findByEmail(request.email()).ifPresent(s -> {
            throw new ConflictException("Já existe aluno com este e-mail");
        });

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Curso não encontrado"));

        Student student = new Student();
        student.setName(request.name());
        student.setEmail(request.email());
        student.setCourse(course);
        student.setStatus(request.status());
        student.setProgress(request.progress());
        student.setGrade(request.grade());
        student.setAttendance(request.attendance());
        student.setEngagementScore(request.engagementScore());
        student.setAvatar(request.avatar());
        student.setLastLogin(LocalDateTime.now());

        return toDto(studentRepository.save(student));
    }

    public StudentResponseDto update(Long id, StudentRequestDto request) {
        Student student = studentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));
        if (!student.getEmail().equalsIgnoreCase(request.email())) {
            studentRepository.findByEmail(request.email()).ifPresent(s -> {
                throw new ConflictException("Já existe aluno com este e-mail");
            });
        }
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Curso não encontrado"));

        student.setName(request.name());
        student.setEmail(request.email());
        student.setCourse(course);
        student.setStatus(request.status());
        student.setProgress(request.progress());
        student.setGrade(request.grade());
        student.setAttendance(request.attendance());
        student.setEngagementScore(request.engagementScore());
        student.setAvatar(request.avatar());

        return toDto(studentRepository.save(student));
    }

    public void delete(Long id) {
        Student student = studentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado"));
        studentRepository.delete(student);
    }

    private StudentResponseDto toDto(Student student) {
        return new StudentResponseDto(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getCourse().getId(),
                student.getCourse().getName(),
                student.getStatus(),
                student.getProgress(),
                student.getGrade(),
                student.getAttendance(),
                student.getEngagementScore(),
                student.getLastLogin(),
                student.getAvatar()
        );
    }
}
