package com.csit321g5.thumbshield.common.repository;

import com.csit321g5.thumbshield.common.entity.CardProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CardProgressRepository extends JpaRepository<CardProgress,Long> {
    long countByLearnerUserIdAndNextReviewAtLessThanEqual(Long learnerId, java.time.LocalDateTime at);
    List<CardProgress> findByCardDeckDeckId(Long deckId);
    List<CardProgress> findByCardDeckCourseCourseId(Long courseId);
}
