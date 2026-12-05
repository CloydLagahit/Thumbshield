package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*; import java.io.Serializable; import java.util.Objects;
@Embeddable public class EnrollmentId implements Serializable {
 private Long learnerId; private Long courseId;
 public EnrollmentId(){} public EnrollmentId(Long l,Long c){learnerId=l;courseId=c;}
 public Long getLearnerId(){return learnerId;} public void setLearnerId(Long v){learnerId=v;}
 public Long getCourseId(){return courseId;} public void setCourseId(Long v){courseId=v;}
 public boolean equals(Object o){if(this==o)return true;if(!(o instanceof EnrollmentId x))return false;return Objects.equals(learnerId,x.learnerId)&&Objects.equals(courseId,x.courseId);}
 public int hashCode(){return Objects.hash(learnerId,courseId);}
}
