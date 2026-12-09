package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.security.AuthContext;
import com.csit321g5.thumbshield.common.security.AuthInterceptor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** TAYO - Distraction apps of the logged-in learner. LEARNER role only (enforced in AuthInterceptor). */
@RestController
@RequestMapping("/api/dashboard/learner/apps")
public class LearnerAppsController {

    private final LearnerAppsService service;

    public LearnerAppsController(LearnerAppsService service) {
        this.service = service;
    }

    @GetMapping
    public List<BlockedAppItem> list(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth) {
        return service.list(auth.userId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BlockedAppItem add(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth,
                              @Valid @RequestBody NewAppRequest request) {
        return service.add(auth.userId(), request);
    }

    @DeleteMapping("/{appId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth, @PathVariable Long appId) {
        service.remove(auth.userId(), appId);
    }
}
