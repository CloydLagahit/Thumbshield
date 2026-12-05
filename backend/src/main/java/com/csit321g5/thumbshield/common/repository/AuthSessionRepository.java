package com.csit321g5.thumbshield.common.repository;

import com.csit321g5.thumbshield.common.entity.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
    Optional<AuthSession> findByTokenHash(String tokenHash);
    List<AuthSession> findByUserUserIdAndRevokedAtIsNull(Long userId);
    void deleteByUserUserId(Long userId);
}
