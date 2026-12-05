package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="interceptionevents")
public class InterceptionEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long eventId;
 @ManyToOne(optional=false) @JoinColumn(name="session_id") private FocusSession session;
@ManyToOne @JoinColumn(name="blocked_app_id") private BlockedApp blockedApp;
@ManyToOne @JoinColumn(name="question_id") private RetrievalQuestion question;
private LocalDateTime triggeredAt; private Integer responseTimeMs; private Boolean isCorrect; private String outcome;
  public Long getEventId(){return eventId;} public void setEventId(Long v){eventId=v;}
 public FocusSession getSession(){return session;} public void setSession(FocusSession v){session=v;}
 public BlockedApp getBlockedApp(){return blockedApp;} public void setBlockedApp(BlockedApp v){blockedApp=v;}
 public RetrievalQuestion getQuestion(){return question;} public void setQuestion(RetrievalQuestion v){question=v;}
 public LocalDateTime getTriggeredAt(){return triggeredAt;} public void setTriggeredAt(LocalDateTime v){triggeredAt=v;}
 public Integer getResponseTimeMs(){return responseTimeMs;} public void setResponseTimeMs(Integer v){responseTimeMs=v;}
 public Boolean getIsCorrect(){return isCorrect;} public void setIsCorrect(Boolean v){isCorrect=v;}
 public String getOutcome(){return outcome;} public void setOutcome(String v){outcome=v;}

}
