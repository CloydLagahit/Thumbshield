package com.csit321g5.thumbshield.lagahit.login;

import com.csit321g5.thumbshield.common.dto.UserSummary;
import com.csit321g5.thumbshield.common.entity.AuthSession;
import com.csit321g5.thumbshield.common.entity.User;
import com.csit321g5.thumbshield.common.exception.ApiException;
import com.csit321g5.thumbshield.common.repository.AuthSessionRepository;
import com.csit321g5.thumbshield.common.repository.UserRepository;
import com.csit321g5.thumbshield.common.security.TokenUtil;
import com.csit321g5.thumbshield.common.service.PasswordService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/** LAGAHIT - Login feature: checks the password and opens a session. */
@Service
public class LoginService {

    private final UserRepository users;
    private final AuthSessionRepository sessions;
    private final PasswordService passwords;
    private final long sessionHours;

    public LoginService(UserRepository users, AuthSessionRepository sessions, PasswordService passwords,
                        @Value("${thumbshield.session.hours:24}") long sessionHours) {
        this.users = users;
        this.sessions = sessions;
        this.passwords = passwords;
        this.sessionHours = sessionHours;
    }

    /** Checks the password and opens a session. The same error is used for "no such email" and "wrong password". */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email().trim()).orElse(null);
        if (user == null || !passwords.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        String token = TokenUtil.newToken();
        AuthSession session = new AuthSession();
        session.setUser(user);
        session.setTokenHash(TokenUtil.sha256(token));
        session.setExpiresAt(LocalDateTime.now().plusHours(sessionHours));
        sessions.save(session);

        return new LoginResponse(token, "Bearer", session.getExpiresAt(), UserSummary.from(user));
    }

    @Transactional(readOnly = true)
    public UserSummary currentUser(Long userId) {
        User user = users.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account no longer exists."));
        return UserSummary.from(user);
    }
}
