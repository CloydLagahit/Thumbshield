package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="courses")
public class Course {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long courseId;
 @NotBlank @Column(nullable=false,unique=true) private String courseCode;
@NotBlank @Column(nullable=false) private String title;
@Column(length=2000) private String description;
@ManyToOne @JoinColumn(name="educator_id") private Educator educator;   // null for a learner's personal "My uploads" course
@com.fasterxml.jackson.annotation.JsonIgnore @ManyToOne @JoinColumn(name="owner_id") private Learner owner;   // set only for personal courses
  public Long getCourseId(){return courseId;} public void setCourseId(Long v){courseId=v;}
 public String getCourseCode(){return courseCode;} public void setCourseCode(String v){courseCode=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public Educator getEducator(){return educator;} public void setEducator(Educator v){educator=v;}
 public Learner getOwner(){return owner;} public void setOwner(Learner v){owner=v;}

}
