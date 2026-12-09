package com.csit321g5.thumbshield.tayo.profile;

import com.csit321g5.thumbshield.common.entity.Course;
import com.csit321g5.thumbshield.common.entity.AuthSession;
import com.csit321g5.thumbshield.common.entity.Educator;
import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.entity.User;
import com.csit321g5.thumbshield.common.exception.ApiException;
import com.csit321g5.thumbshield.common.repository.AuthSessionRepository;
import com.csit321g5.thumbshield.common.repository.CourseRepository;
import com.csit321g5.thumbshield.common.repository.UserRepository;
import com.csit321g5.thumbshield.common.service.PasswordService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class ProfileService {

    private final UserRepository users;
    private final AuthSessionRepository sessions;
    private final PasswordService passwords;
    private final CourseRepository courses;

    public ProfileService(UserRepository users, AuthSessionRepository sessions, PasswordService passwords,
                          CourseRepository courses) {
        this.users = users;
        this.sessions = sessions;
        this.passwords = passwords;
        this.courses = courses;
    }

    @Transactional(readOnly = true)
    public ProfileResponse get(Long userId) {
        return ProfileResponse.from(load(userId));
    }

    @Transactional
    public ProfileResponse update(Long userId, UpdateProfileRequest request) {
        User user = load(userId);

        String email = request.email().trim();
        if (!email.equalsIgnoreCase(user.getEmail()) && users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "That email is already in use.");
        }
        user.setFname(request.fname().trim());
        user.setLname(request.lname().trim());
        user.setEmail(email);

        if (user instanceof Learner learner) {
            if (request.dailyFocusGoalMin() != null) {
                learner.setDailyFocusGoalMin(request.dailyFocusGoalMin());
            }
            if (request.preferredContentMode() != null) {
                learner.setPreferredContentMode(request.preferredContentMode());
            }
            if (request.strictnessTier() != null) {
                learner.setStrictnessTier(request.strictnessTier());
            }
            if (request.passThreshold() != null) {
                learner.setPassThreshold(request.passThreshold());
            }
            if (request.cooldownSec() != null) {
                learner.setCooldownSec(request.cooldownSec());
            }
        } else if (user instanceof Educator educator) {
            String newCourse = request.teachingCourse() == null ? "" : request.teachingCourse().trim();
            if (!newCourse.isEmpty()) {
                educator.setTeachingCourse(newCourse);
                // Keep the course made at sign-up (code EDU-...) named the same as what the teacher teaches.
                for (Course course : courses.findByEducatorUserId(userId)) {
                    if (course.getCourseCode().startsWith("EDU-")) {
                        course.setTitle(newCourse);
                        courses.save(course);
                    }
                }
            }
        }
        // Admin: only name and email can be changed here; permissionLevel is not self-service.

        return ProfileResponse.from(users.save(user));
    }

    /** Needs the current password. All other logged-in sessions of this user are ended. */
    @Transactional
    public void changePassword(Long userId, Long currentSessionId, ChangePasswordRequest request) {
        User user = load(userId);
        if (!passwords.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }
        if (request.currentPassword().equals(request.newPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "New password must be different from the current one.");
        }
        user.setPasswordHash(passwords.hash(request.newPassword()));
        users.save(user);

        LocalDateTime now = LocalDateTime.now();
        for (AuthSession session : sessions.findByUserUserIdAndRevokedAtIsNull(userId)) {
            if (!session.getSessionId().equals(currentSessionId)) {
                session.setRevokedAt(now);
                sessions.save(session);
            }
        }
    }

    private User load(Long userId) {
        return users.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
    }
}
