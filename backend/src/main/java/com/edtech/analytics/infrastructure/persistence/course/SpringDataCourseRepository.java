package com.edtech.analytics.infrastructure.persistence.course;

import com.edtech.analytics.domain.course.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataCourseRepository extends JpaRepository<Course, Long> {
}
