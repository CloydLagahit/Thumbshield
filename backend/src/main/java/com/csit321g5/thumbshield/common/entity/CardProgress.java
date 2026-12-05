package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="cardprogresss")
public class CardProgress {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long progressId;
 @ManyToOne(optional=false) @JoinColumn(name="learner_id") private Learner learner;
@ManyToOne(optional=false) @JoinColumn(name="card_id") private MicroCard card;
private Integer masteryLevel=0; private LocalDateTime lastReviewedAt; private LocalDateTime nextReviewAt;
  public Long getProgressId(){return progressId;} public void setProgressId(Long v){progressId=v;}
 public Learner getLearner(){return learner;} public void setLearner(Learner v){learner=v;}
 public MicroCard getCard(){return card;} public void setCard(MicroCard v){card=v;}
 public Integer getMasteryLevel(){return masteryLevel;} public void setMasteryLevel(Integer v){masteryLevel=v;}
 public LocalDateTime getLastReviewedAt(){return lastReviewedAt;} public void setLastReviewedAt(LocalDateTime v){lastReviewedAt=v;}
 public LocalDateTime getNextReviewAt(){return nextReviewAt;} public void setNextReviewAt(LocalDateTime v){nextReviewAt=v;}

}
