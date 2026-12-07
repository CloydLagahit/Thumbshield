package com.csit321g5.thumbshield.lagahit.login;

import com.csit321g5.thumbshield.common.dto.UserSummary;
import com.csit321g5.thumbshield.common.security.AuthContext;
import com.csit321g5.thumbshield.common.security.AuthInterceptor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final LoginService service;

    public LoginController(LoginService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest body) {
        return service.login(body);
    }

    @GetMapping("/me")
    public UserSummary me(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth) {
        return service.currentUser(auth.userId());
    }
}
