package com.csit321g5.thumbshield.common.repository;

import com.csit321g5.thumbshield.common.entity.FocusSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FocusSessionRepository extends JpaRepository<FocusSession,Long> {
    List<FocusSession> findByLearnerUserId(Long learnerId);
}
