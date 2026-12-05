package com.csit321g5.thumbshield.lagahit.logout;

import com.csit321g5.thumbshield.common.repository.AuthSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/** LAGAHIT - Logout feature. */
@Service
public class LogoutService {

    private final AuthSessionRepository sessions;

    public LogoutService(AuthSessionRepository sessions) {
        this.sessions = sessions;
    }

    /** Ends one session. The token stops working immediately. */
    @Transactional
    public void logout(Long sessionId) {
        sessions.findById(sessionId).ifPresent(session -> {
            session.setRevokedAt(LocalDateTime.now());
            sessions.save(session);
        });
    }
}
