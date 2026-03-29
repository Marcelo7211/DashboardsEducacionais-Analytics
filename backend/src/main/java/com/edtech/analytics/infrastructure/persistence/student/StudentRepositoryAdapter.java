package com.edtech.analytics.infrastructure.persistence.student;

import com.edtech.analytics.domain.student.Student;
import com.edtech.analytics.domain.student.StudentRepository;
import com.edtech.analytics.domain.student.StudentStatus;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class StudentRepositoryAdapter implements StudentRepository {

    private final SpringDataStudentRepository repository;

    public StudentRepositoryAdapter(SpringDataStudentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Page<Student> findAll(String search, StudentStatus status, Long courseId, Pageable pageable) {
        Specification<Student> spec = Specification.where(null);

        if (search != null && !search.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("email")), "%" + search.toLowerCase() + "%")
            ));
        }

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        if (courseId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.join("course", JoinType.INNER).get("id"), courseId));
        }

        return repository.findAll(spec, pageable);
    }

    @Override
    public Optional<Student> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    @Override
    public Student save(Student student) {
        return repository.save(student);
    }

    @Override
    public void delete(Student student) {
        repository.delete(student);
    }
}
