package com.csit321g5.thumbshield.lagahit.logout;

import com.csit321g5.thumbshield.common.repository.AuthSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class LogoutService {

    private final AuthSessionRepository sessions;

    public LogoutService(AuthSessionRepository sessions) {
        this.sessions = sessions;
    }

    @Transactional
    public void logout(Long sessionId) {
        sessions.findById(sessionId).ifPresent(session -> {
            session.setRevokedAt(LocalDateTime.now());
            sessions.save(session);
        });
    }
}
