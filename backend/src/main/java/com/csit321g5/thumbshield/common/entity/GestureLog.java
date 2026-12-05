package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="gesturelogs")
public class GestureLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long logId;
 @ManyToOne(optional=false) @JoinColumn(name="session_id") private FocusSession session;
@ManyToOne @JoinColumn(name="card_id") private MicroCard card;
@NotBlank private String gestureType; private Boolean isAccurate; private LocalDateTime loggedAt=LocalDateTime.now();
  public Long getLogId(){return logId;} public void setLogId(Long v){logId=v;}
 public FocusSession getSession(){return session;} public void setSession(FocusSession v){session=v;}
 public MicroCard getCard(){return card;} public void setCard(MicroCard v){card=v;}
 public String getGestureType(){return gestureType;} public void setGestureType(String v){gestureType=v;}
 public Boolean getIsAccurate(){return isAccurate;} public void setIsAccurate(Boolean v){isAccurate=v;}
 public LocalDateTime getLoggedAt(){return loggedAt;} public void setLoggedAt(LocalDateTime v){loggedAt=v;}

}
