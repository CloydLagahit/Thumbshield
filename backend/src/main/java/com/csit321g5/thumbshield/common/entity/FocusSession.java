package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="focussessions")
public class FocusSession {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long sessionId;
 @ManyToOne(optional=false) @JoinColumn(name="learner_id") private Learner learner;
@ManyToOne @JoinColumn(name="deck_id") private Deck deck;
@NotNull @Min(1) private Integer plannedMin;
private LocalDateTime startTime; private LocalDateTime endTime;
@Enumerated(EnumType.STRING) @Column(nullable=false) private FocusStatus status=FocusStatus.PLANNED;
  public Long getSessionId(){return sessionId;} public void setSessionId(Long v){sessionId=v;}
 public Learner getLearner(){return learner;} public void setLearner(Learner v){learner=v;}
 public Deck getDeck(){return deck;} public void setDeck(Deck v){deck=v;}
 public Integer getPlannedMin(){return plannedMin;} public void setPlannedMin(Integer v){plannedMin=v;}
 public LocalDateTime getStartTime(){return startTime;} public void setStartTime(LocalDateTime v){startTime=v;}
 public LocalDateTime getEndTime(){return endTime;} public void setEndTime(LocalDateTime v){endTime=v;}
 public FocusStatus getStatus(){return status;} public void setStatus(FocusStatus v){status=v;}

}
