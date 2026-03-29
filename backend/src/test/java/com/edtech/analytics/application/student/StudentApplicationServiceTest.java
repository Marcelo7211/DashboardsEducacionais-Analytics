package com.edtech.analytics.application.student;

import com.edtech.analytics.application.common.ConflictException;
import com.edtech.analytics.application.common.ResourceNotFoundException;
import com.edtech.analytics.domain.course.Course;
import com.edtech.analytics.domain.course.CourseRepository;
import com.edtech.analytics.domain.student.Student;
import com.edtech.analytics.domain.student.StudentRepository;
import com.edtech.analytics.domain.student.StudentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentApplicationServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private StudentApplicationService service;

    private Course course;
    private Student student;

    @BeforeEach
    void setUp() {
        course = new Course();
        course.setId(1L);
        course.setName("Curso A");

        student = new Student();
        student.setId(10L);
        student.setName("Aluno A");
        student.setEmail("aluno@mail.com");
        student.setCourse(course);
        student.setStatus(StudentStatus.ATIVO);
        student.setProgress(50);
        student.setGrade(7.5);
        student.setAttendance(90.0);
        student.setEngagementScore(80);
        student.setLastLogin(LocalDateTime.now());
    }

    @Test
    void shouldListStudents() {
        Page<Student> page = new PageImpl<>(List.of(student));
        when(studentRepository.findAll(any(), any(), any(), any())).thenReturn(page);

        Page<StudentResponseDto> result = service.findAll(null, null, null, PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertEquals("Aluno A", result.getContent().getFirst().name());
    }

    @Test
    void shouldCreateStudent() {
        StudentRequestDto request = new StudentRequestDto("Novo", "novo@mail.com", 1L, StudentStatus.ATIVO, 0, 0.0, 0.0, 0, null);
        when(studentRepository.findByEmail("novo@mail.com")).thenReturn(Optional.empty());
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student arg = invocation.getArgument(0);
            arg.setId(22L);
            return arg;
        });

        StudentResponseDto result = service.create(request);

        assertEquals(22L, result.id());
        assertEquals("Novo", result.name());
    }

    @Test
    void shouldThrowConflictWhenEmailAlreadyExists() {
        StudentRequestDto request = new StudentRequestDto("Novo", "novo@mail.com", 1L, StudentStatus.ATIVO, 0, 0.0, 0.0, 0, null);
        when(studentRepository.findByEmail("novo@mail.com")).thenReturn(Optional.of(student));

        assertThrows(ConflictException.class, () -> service.create(request));
    }

    @Test
    void shouldDeleteStudent() {
        when(studentRepository.findById(10L)).thenReturn(Optional.of(student));

        service.delete(10L);

        verify(studentRepository).delete(student);
    }

    @Test
    void shouldThrowWhenStudentNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }
}
