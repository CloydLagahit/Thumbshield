package com.csit321g5.thumbshield.common.repository;

import com.csit321g5.thumbshield.common.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course,Long> {
    List<Course> findByEducatorUserId(Long educatorId);
    /** The personal "My uploads" course of a learner, if they already have one. */
    Optional<Course> findFirstByOwnerUserId(Long learnerId);
}
