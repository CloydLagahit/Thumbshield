package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
@Entity @Table(name="users") @Inheritance(strategy=InheritanceType.JOINED)
@DiscriminatorColumn(name="role", discriminatorType=DiscriminatorType.STRING)
public abstract class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long userId;
 @NotBlank @Column(nullable=false) private String fname;
 @NotBlank @Column(nullable=false) private String lname;
 @Email @NotBlank @Column(nullable=false,unique=true) private String email;
 @com.fasterxml.jackson.annotation.JsonProperty(access=com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY) @NotBlank @Column(nullable=false) private String passwordHash;
 @Column(nullable=false,updatable=false) private LocalDateTime createdAt=LocalDateTime.now();
 public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
 public String getFname(){return fname;} public void setFname(String v){fname=v;}
 public String getLname(){return lname;} public void setLname(String v){lname=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
