package com.csit321g5.thumbshield.common.repository;

import com.csit321g5.thumbshield.common.entity.InterceptionEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InterceptionEventRepository extends JpaRepository<InterceptionEvent,Long> {
    List<InterceptionEvent> findBySessionLearnerUserId(Long learnerId);
    List<InterceptionEvent> findBySessionDeckCourseCourseId(Long courseId);
}
