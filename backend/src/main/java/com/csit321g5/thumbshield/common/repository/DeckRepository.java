package com.csit321g5.thumbshield.common.repository;

import com.csit321g5.thumbshield.common.entity.Deck;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeckRepository extends JpaRepository<Deck,Long> {
    List<Deck> findByCourseCourseId(Long courseId);
}
