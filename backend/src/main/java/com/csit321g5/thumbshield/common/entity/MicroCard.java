package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="microcards")
public class MicroCard {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long cardId;
 @NotBlank @Column(nullable=false) private String title;
@NotBlank @Column(nullable=false,columnDefinition="TEXT") private String bodyText;
private String diagramUrl; private String audioUrl; private Integer position;
@ManyToOne(optional=false) @JoinColumn(name="deck_id") private Deck deck;
  public Long getCardId(){return cardId;} public void setCardId(Long v){cardId=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getBodyText(){return bodyText;} public void setBodyText(String v){bodyText=v;}
 public String getDiagramUrl(){return diagramUrl;} public void setDiagramUrl(String v){diagramUrl=v;}
 public String getAudioUrl(){return audioUrl;} public void setAudioUrl(String v){audioUrl=v;}
 public Integer getPosition(){return position;} public void setPosition(Integer v){position=v;}
 public Deck getDeck(){return deck;} public void setDeck(Deck v){deck=v;}

}
