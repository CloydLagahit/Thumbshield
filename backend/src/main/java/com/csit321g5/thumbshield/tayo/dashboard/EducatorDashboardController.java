package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.entity.Course;
import com.csit321g5.thumbshield.common.security.AuthContext;
import com.csit321g5.thumbshield.common.security.AuthInterceptor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Educator overview. EDUCATOR role only (enforced in AuthInterceptor). */
@RestController
@RequestMapping("/api/dashboard/educator")
public class EducatorDashboardController {

    private final DashboardService service;
    private final EducatorCourseService courseService;

    public EducatorDashboardController(DashboardService service, EducatorCourseService courseService) {
        this.service = service;
        this.courseService = courseService;
    }

    @GetMapping
    public EducatorDashboard get(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth) {
        return service.educatorDashboard(auth.userId());
    }

    /** Add another course owned by this teacher (shows up in the Upload lessons dropdown). */
    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public Course addCourse(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth,
                            @Valid @RequestBody NewCourseRequest request) {
        return courseService.create(auth.userId(), request);
    }
}
