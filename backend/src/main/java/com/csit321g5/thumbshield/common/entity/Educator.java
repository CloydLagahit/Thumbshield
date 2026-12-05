package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
@Entity @Table(name="educators") @DiscriminatorValue("EDUCATOR")
public class Educator extends User {
 // The one course (subject) this teacher teaches, typed at sign-up. Replaces Institution + Department.
 private String teachingCourse;
 public String getTeachingCourse(){return teachingCourse;} public void setTeachingCourse(String v){teachingCourse=v;}

}
