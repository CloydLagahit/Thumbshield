package com.csit321g5.thumbshield.common.repository;

import com.csit321g5.thumbshield.common.entity.GestureLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GestureLogRepository extends JpaRepository<GestureLog,Long> {
    List<GestureLog> findBySessionLearnerUserId(Long learnerId);
}
