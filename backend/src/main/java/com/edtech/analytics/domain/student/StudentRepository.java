package com.edtech.analytics.domain.student;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentRepository {
    Page<Student> findAll(String search, StudentStatus status, Long courseId, Pageable pageable);
    Optional<Student> findById(Long id);
    Optional<Student> findByEmail(String email);
    Student save(Student student);
    void delete(Student student);
}
