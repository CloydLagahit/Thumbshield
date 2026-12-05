package com.csit321g5.thumbshield.lagahit.logout;

import com.csit321g5.thumbshield.common.security.AuthContext;
import com.csit321g5.thumbshield.common.security.AuthInterceptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** LAGAHIT - Logout feature. */
@RestController
@RequestMapping("/api/auth")
public class LogoutController {

    private final LogoutService service;

    public LogoutController(LogoutService service) {
        this.service = service;
    }

    /** Ends the current session. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth) {
        service.logout(auth.sessionId());
        return ResponseEntity.noContent().build();
    }
}
