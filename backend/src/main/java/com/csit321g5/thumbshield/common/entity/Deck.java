package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="decks")
public class Deck {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long deckId;
 @NotBlank @Column(nullable=false) private String title;
private String sourceFile;
@ManyToOne(optional=false) @JoinColumn(name="course_id") private Course course;
  public Long getDeckId(){return deckId;} public void setDeckId(Long v){deckId=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getSourceFile(){return sourceFile;} public void setSourceFile(String v){sourceFile=v;}
 public Course getCourse(){return course;} public void setCourse(Course v){course=v;}

}
