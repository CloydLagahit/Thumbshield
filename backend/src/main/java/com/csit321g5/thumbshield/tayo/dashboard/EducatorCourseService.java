package com.csit321g5.thumbshield.tayo.dashboard;

import com.csit321g5.thumbshield.common.entity.Course;
import com.csit321g5.thumbshield.common.entity.Educator;
import com.csit321g5.thumbshield.common.exception.ApiException;
import com.csit321g5.thumbshield.common.repository.CourseRepository;
import com.csit321g5.thumbshield.common.repository.EducatorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** TAYO - lets a teacher add more courses, so lessons can be uploaded into any of their courses. */
@Service
public class EducatorCourseService {

    private final CourseRepository courses;
    private final EducatorRepository educators;

    public EducatorCourseService(CourseRepository courses, EducatorRepository educators) {
        this.courses = courses;
        this.educators = educators;
    }

    @Transactional
    public Course create(Long educatorId, NewCourseRequest request) {
        Educator educator = educators.findById(educatorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Educator not found."));

        String code = request.courseCode() == null ? "" : request.courseCode().trim();
        if (code.isEmpty()) {
            // No code typed: EDU-<teacherId>-<next number>, skipping any that are taken.
            int n = courses.findByEducatorUserId(educatorId).size() + 1;
            code = "EDU-" + educatorId + "-" + n;
            while (courses.existsByCourseCodeIgnoreCase(code)) {
                n++;
                code = "EDU-" + educatorId + "-" + n;
            }
        } else if (courses.existsByCourseCodeIgnoreCase(code)) {
            throw new ApiException(HttpStatus.CONFLICT, "That course code is already used. Pick another code.");
        }

        Course course = new Course();
        course.setCourseCode(code);
        course.setTitle(request.title().trim());
        course.setDescription("Lessons by " + educator.getFname() + " " + educator.getLname() + ".");
        course.setEducator(educator);
        return courses.save(course);
    }
}
