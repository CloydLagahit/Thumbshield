package com.csit321g5.thumbshield.common.repository;

import com.csit321g5.thumbshield.common.entity.Enrollment;
import com.csit321g5.thumbshield.common.entity.EnrollmentId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, EnrollmentId> {
    List<Enrollment> findByIdLearnerId(Long learnerId);
    List<Enrollment> findByIdCourseId(Long courseId);
}