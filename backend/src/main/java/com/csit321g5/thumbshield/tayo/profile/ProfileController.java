package com.csit321g5.thumbshield.tayo.profile;

import com.csit321g5.thumbshield.common.security.AuthContext;
import com.csit321g5.thumbshield.common.security.AuthInterceptor;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The logged-in user's own profile. The user comes from the token, never from the URL. */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService service;

    public ProfileController(ProfileService service) {
        this.service = service;
    }

    @GetMapping
    public ProfileResponse get(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth) {
        return service.get(auth.userId());
    }

    @PutMapping
    public ProfileResponse update(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth,
                                  @Valid @RequestBody UpdateProfileRequest body) {
        return service.update(auth.userId(), body);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth,
                                               @Valid @RequestBody ChangePasswordRequest body) {
        service.changePassword(auth.userId(), auth.sessionId(), body);
        return ResponseEntity.noContent().build();
    }
}
