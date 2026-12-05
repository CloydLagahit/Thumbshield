package com.csit321g5.thumbshield.common.security;

import com.csit321g5.thumbshield.common.exception.ApiException;
import com.csit321g5.thumbshield.common.entity.AuthSession;
import com.csit321g5.thumbshield.common.dto.UserSummary;
import com.csit321g5.thumbshield.common.entity.UserRole;
import com.csit321g5.thumbshield.common.repository.AuthSessionRepository;
import com.csit321g5.thumbshield.lagahit.enrollremove.EnrollRemoveController;
import com.csit321g5.thumbshield.tayo.pdfreviewer.PdfUploadController;
import com.csit321g5.thumbshield.tayo.crud.AdminController;
import com.csit321g5.thumbshield.tayo.crud.CourseController;
import com.csit321g5.thumbshield.tayo.crud.DeckController;
import com.csit321g5.thumbshield.tayo.crud.EducatorController;
import com.csit321g5.thumbshield.tayo.crud.LearnerController;
import com.csit321g5.thumbshield.tayo.crud.MicroCardController;
import com.csit321g5.thumbshield.tayo.crud.RetrievalQuestionController;
import com.csit321g5.thumbshield.tayo.dashboard.EducatorDashboardController;
import com.csit321g5.thumbshield.tayo.dashboard.LearnerDashboardController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Runs before every /api request except register and login.
 * 1) Reads "Authorization: Bearer token" and finds a live (not expired, not logged-out) session.
 * 2) Checks the user's role against the access rules below.
 * 3) Stores an AuthContext on the request so controllers know who is calling.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String AUTH_CONTEXT = "authContext";

    private static final Set<UserRole> ADMIN_ONLY = EnumSet.of(UserRole.ADMIN);
    private static final Set<UserRole> STAFF = EnumSet.of(UserRole.EDUCATOR, UserRole.ADMIN);

    /** Controllers that only these roles may use (every HTTP method). */
    private static final Map<Class<?>, Set<UserRole>> RESTRICTED = Map.of(
            AdminController.class, ADMIN_ONLY,
            LearnerController.class, ADMIN_ONLY,
            EducatorController.class, ADMIN_ONLY,
            LearnerDashboardController.class, EnumSet.of(UserRole.LEARNER),
            EnrollRemoveController.class, EnumSet.of(UserRole.LEARNER),
            PdfUploadController.class, EnumSet.of(UserRole.EDUCATOR),
            EducatorDashboardController.class, EnumSet.of(UserRole.EDUCATOR));

    /** Controllers where anyone logged in may read, but only staff may create, change or delete. */
    private static final Map<Class<?>, Set<UserRole>> WRITE_RESTRICTED = Map.of(
            CourseController.class, STAFF,
            DeckController.class, STAFF,
            MicroCardController.class, STAFF,
            RetrievalQuestionController.class, STAFF);

    private final AuthSessionRepository sessions;

    public AuthInterceptor(AuthSessionRepository sessions) {
        this.sessions = sessions;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Browsers send an OPTIONS "preflight" request before cross-origin calls; it carries no token.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Login required. Send the header: Authorization: Bearer <token>");
        }
        String token = header.substring("Bearer ".length()).trim();

        AuthSession session = sessions.findByTokenHash(TokenUtil.sha256(token))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid session. Please log in again."));
        if (session.getRevokedAt() != null || session.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Session expired or logged out. Please log in again.");
        }

        UserRole role = UserSummary.roleOf(session.getUser());
        checkRole(handler, request.getMethod(), role);

        request.setAttribute(AUTH_CONTEXT, new AuthContext(session.getUser().getUserId(), role, session.getSessionId()));
        return true;
    }

    private void checkRole(Object handler, String httpMethod, UserRole role) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return;
        }
        Class<?> controller = handlerMethod.getBeanType();

        Set<UserRole> allowed = RESTRICTED.get(controller);
        if (allowed == null && isWrite(httpMethod)) {
            allowed = WRITE_RESTRICTED.get(controller);
        }
        if (allowed != null && !allowed.contains(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your role (" + role + ") is not allowed to do this.");
        }
    }

    private boolean isWrite(String httpMethod) {
        return !("GET".equalsIgnoreCase(httpMethod) || "HEAD".equalsIgnoreCase(httpMethod));
    }
}
