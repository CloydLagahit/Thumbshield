package com.csit321g5.thumbshield.lagahit.enrollremove;

import com.csit321g5.thumbshield.common.security.AuthContext;
import com.csit321g5.thumbshield.common.security.AuthInterceptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/** LAGAHIT - Enroll / remove (join or leave a course). LEARNER role only (enforced in AuthInterceptor). */
@RestController
@RequestMapping("/api/dashboard/learner/courses")
public class EnrollRemoveController {

    private final EnrollRemoveService service;

    public EnrollRemoveController(EnrollRemoveService service) {
        this.service = service;
    }

    /** Every course, with a flag saying whether the logged-in learner already joined it. */
    @GetMapping
    public List<CourseCatalogItem> courses(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth) {
        return service.catalog(auth.userId());
    }

    /** Enroll in a course. */
    @PostMapping("/{courseId}/enroll")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void enroll(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth, @PathVariable Long courseId) {
        service.enroll(auth.userId(), courseId);
    }

    /** Remove (leave) a course. */
    @DeleteMapping("/{courseId}/enroll")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@RequestAttribute(AuthInterceptor.AUTH_CONTEXT) AuthContext auth, @PathVariable Long courseId) {
        service.leave(auth.userId(), courseId);
    }
}
