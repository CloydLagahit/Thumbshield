package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.entity.Educator;
import com.csit321g5.thumbshield.common.security.AuthContext;
import com.csit321g5.thumbshield.common.security.AuthInterceptor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Educator overview. EDUCATOR role only (enforced in AuthInterceptor). */
@RestController
@RequestMapping("/api/dashboard/educator")
public class EducatorDashboardController {

    private final DashboardService service;

    public EducatorDashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping
    public EducatorDashboard get(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth) {
        return service.educatorDashboard(auth.userId());
    }
}
