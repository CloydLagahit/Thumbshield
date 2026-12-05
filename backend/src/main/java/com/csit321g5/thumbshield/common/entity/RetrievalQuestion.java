package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="retrievalquestions")
public class RetrievalQuestion {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long questionId;
 @ManyToOne(optional=false) @JoinColumn(name="card_id") private MicroCard card;
@NotBlank @Column(nullable=false,columnDefinition="TEXT") private String prompt;
@Enumerated(EnumType.STRING) @Column(nullable=false) private QuestionType questionType;
@Column(columnDefinition="TEXT") private String options;
@NotBlank @Column(nullable=false) private String correctAnswer;
  public Long getQuestionId(){return questionId;} public void setQuestionId(Long v){questionId=v;}
 public MicroCard getCard(){return card;} public void setCard(MicroCard v){card=v;}
 public String getPrompt(){return prompt;} public void setPrompt(String v){prompt=v;}
 public QuestionType getQuestionType(){return questionType;} public void setQuestionType(QuestionType v){questionType=v;}
 public String getOptions(){return options;} public void setOptions(String v){options=v;}
 public String getCorrectAnswer(){return correctAnswer;} public void setCorrectAnswer(String v){correctAnswer=v;}

}
