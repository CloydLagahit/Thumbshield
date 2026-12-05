package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="blockedapps")
public class BlockedApp {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long blockedAppId;
 @ManyToOne(optional=false) @JoinColumn(name="learner_id") private Learner learner;
@NotBlank @Column(nullable=false) private String packageName;
private String appLabel;
@Enumerated(EnumType.STRING) private AppTier tier=AppTier.HARD_BLOCK;
  public Long getBlockedAppId(){return blockedAppId;} public void setBlockedAppId(Long v){blockedAppId=v;}
 public Learner getLearner(){return learner;} public void setLearner(Learner v){learner=v;}
 public String getPackageName(){return packageName;} public void setPackageName(String v){packageName=v;}
 public String getAppLabel(){return appLabel;} public void setAppLabel(String v){appLabel=v;}
 public AppTier getTier(){return tier;} public void setTier(AppTier v){tier=v;}

}
