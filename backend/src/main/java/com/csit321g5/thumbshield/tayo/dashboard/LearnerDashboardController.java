package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.security.AuthContext;
import com.csit321g5.thumbshield.common.security.AuthInterceptor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** TAYO - Learner dashboard (Home screen). LEARNER role only (enforced in AuthInterceptor). */
@RestController
@RequestMapping("/api/dashboard/learner")
public class LearnerDashboardController {

    private final DashboardService service;

    public LearnerDashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping
    public LearnerDashboard get(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth) {
        return service.learnerDashboard(auth.userId());
    }
}
