package com.csit321g5.thumbshield.lagahit.register;

import com.csit321g5.thumbshield.common.dto.UserSummary;
import com.csit321g5.thumbshield.common.entity.Course;
import com.csit321g5.thumbshield.common.entity.Educator;
import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.entity.User;
import com.csit321g5.thumbshield.common.entity.UserRole;
import com.csit321g5.thumbshield.common.exception.ApiException;
import com.csit321g5.thumbshield.common.repository.CourseRepository;
import com.csit321g5.thumbshield.common.repository.UserRepository;
import com.csit321g5.thumbshield.common.service.PasswordService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** LAGAHIT - Register feature: public sign-up. */
@Service
public class RegisterService {

    private final UserRepository users;
    private final CourseRepository courses;
    private final PasswordService passwords;

    public RegisterService(UserRepository users, CourseRepository courses, PasswordService passwords) {
        this.users = users;
        this.courses = courses;
        this.passwords = passwords;
    }

    /** Public sign-up. Only LEARNER and EDUCATOR can be created this way. */
    @Transactional
    public UserSummary register(RegisterRequest request) {
        if (request.role() == UserRole.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin accounts cannot be created through registration.");
        }
        String email = request.email().trim();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "That email is already registered.");
        }

        User user;
        String teachingCourse = request.teachingCourse() == null ? "" : request.teachingCourse().trim();
        if (request.role() == UserRole.EDUCATOR) {
            // A teacher must tell us what they teach.
            if (teachingCourse.isEmpty()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Please enter the course you teach.");
            }
            Educator educator = new Educator();
            educator.setTeachingCourse(teachingCourse);
            user = educator;
        } else {
            user = new Learner();
        }
        user.setFname(request.fname().trim());
        user.setLname(request.lname().trim());
        user.setEmail(email);
        user.setPasswordHash(passwords.hash(request.password()));
        User saved = users.save(user);

        // Give the new teacher a course to put lessons in, named after what they teach.
        if (saved instanceof Educator teacher) {
            Course course = new Course();
            course.setCourseCode("EDU-" + teacher.getUserId());
            course.setTitle(teachingCourse);
            course.setDescription("Lessons by " + teacher.getFname() + " " + teacher.getLname() + ".");
            course.setEducator(teacher);
            courses.save(course);
        }
        return UserSummary.from(saved);
    }
}
