package com.edtech.analytics.infrastructure.persistence.student;

import com.edtech.analytics.domain.student.Student;
import com.edtech.analytics.domain.student.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SpringDataStudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByEmail(String email);
    Page<Student> findByStatus(StudentStatus status, Pageable pageable);
}
