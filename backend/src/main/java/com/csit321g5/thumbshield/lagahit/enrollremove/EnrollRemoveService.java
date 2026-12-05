package com.csit321g5.thumbshield.lagahit.enrollremove;

import com.csit321g5.thumbshield.common.exception.ApiException;
import com.csit321g5.thumbshield.common.entity.Course;
import com.csit321g5.thumbshield.common.entity.Enrollment;
import com.csit321g5.thumbshield.common.entity.EnrollmentId;
import com.csit321g5.thumbshield.common.entity.Learner;
import com.csit321g5.thumbshield.common.repository.CourseRepository;
import com.csit321g5.thumbshield.common.repository.DeckRepository;
import com.csit321g5.thumbshield.common.repository.EnrollmentRepository;
import com.csit321g5.thumbshield.common.repository.LearnerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Lets a learner browse every course and join or leave one. */
@Service
public class EnrollRemoveService {

    private final CourseRepository courses;
    private final DeckRepository decks;
    private final EnrollmentRepository enrollments;
    private final LearnerRepository learners;

    public EnrollRemoveService(CourseRepository courses, DeckRepository decks,
                          EnrollmentRepository enrollments, LearnerRepository learners) {
        this.courses = courses;
        this.decks = decks;
        this.enrollments = enrollments;
        this.learners = learners;
    }

    @Transactional(readOnly = true)
    public List<CourseCatalogItem> catalog(Long learnerId) {
        Set<Long> joined = enrollments.findByIdLearnerId(learnerId).stream()
                .map(e -> e.getId().getCourseId())
                .collect(Collectors.toSet());
        return courses.findAll().stream()
                // other learners' personal "My uploads" courses stay private
                .filter(c -> c.getOwner() == null || c.getOwner().getUserId().equals(learnerId))
                .map(c -> new CourseCatalogItem(
                        c.getCourseId(), c.getCourseCode(), c.getTitle(), c.getDescription(),
                        c.getEducator() == null ? "You" : c.getEducator().getFname() + " " + c.getEducator().getLname(),
                        decks.findByCourseCourseId(c.getCourseId()).size(),
                        joined.contains(c.getCourseId()),
                        c.getOwner() != null))
                .toList();
    }

    /** Joining twice is harmless: the second call does nothing. */
    @Transactional
    public void enroll(Long learnerId, Long courseId) {
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));
        EnrollmentId id = new EnrollmentId(learnerId, courseId);
        if (enrollments.existsById(id)) {
            return;
        }
        Learner learner = learners.findById(learnerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Learner not found."));
        Enrollment enrollment = new Enrollment();
        enrollment.setId(id);
        enrollment.setLearner(learner);
        enrollment.setCourse(course);
        enrollments.save(enrollment);
    }

    @Transactional
    public void leave(Long learnerId, Long courseId) {
        EnrollmentId id = new EnrollmentId(learnerId, courseId);
        if (enrollments.existsById(id)) {
            enrollments.deleteById(id);
        }
    }
}
