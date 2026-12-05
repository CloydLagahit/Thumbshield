package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
@Entity @Table(name="learners") @DiscriminatorValue("LEARNER")
public class Learner extends User {
 private Integer dailyFocusGoalMin=60; private String preferredContentMode="TEXT"; private String strictnessTier="HARD_BLOCK"; private Integer passThreshold=1; private Integer cooldownSec=30;
  public Integer getDailyFocusGoalMin(){return dailyFocusGoalMin;} public void setDailyFocusGoalMin(Integer v){dailyFocusGoalMin=v;}
 public String getPreferredContentMode(){return preferredContentMode;} public void setPreferredContentMode(String v){preferredContentMode=v;}
 public String getStrictnessTier(){return strictnessTier;} public void setStrictnessTier(String v){strictnessTier=v;}
 public Integer getPassThreshold(){return passThreshold;} public void setPassThreshold(Integer v){passThreshold=v;}
 public Integer getCooldownSec(){return cooldownSec;} public void setCooldownSec(Integer v){cooldownSec=v;}

}
