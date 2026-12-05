package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="enrollments") public class Enrollment {
 @EmbeddedId private EnrollmentId id=new EnrollmentId();
 @ManyToOne @MapsId("learnerId") @JoinColumn(name="learner_id") private Learner learner;
 @ManyToOne @MapsId("courseId") @JoinColumn(name="course_id") private Course course;
 private LocalDateTime enrolledAt=LocalDateTime.now();
 public EnrollmentId getId(){return id;} public void setId(EnrollmentId v){id=v;}
 public Learner getLearner(){return learner;} public void setLearner(Learner v){learner=v;}
 public Course getCourse(){return course;} public void setCourse(Course v){course=v;}
 public LocalDateTime getEnrolledAt(){return enrolledAt;} public void setEnrolledAt(LocalDateTime v){enrolledAt=v;}
}
