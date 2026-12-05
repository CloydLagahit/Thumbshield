package com.csit321g5.thumbshield.common.repository;

import com.csit321g5.thumbshield.common.entity.MicroCard;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MicroCardRepository extends JpaRepository<MicroCard,Long> {
    long countByDeckDeckId(Long deckId);
}
