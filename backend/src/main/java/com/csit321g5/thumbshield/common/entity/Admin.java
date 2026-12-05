package com.csit321g5.thumbshield.common.entity;
import jakarta.persistence.*;
@Entity @Table(name="admins") @DiscriminatorValue("ADMIN")
public class Admin extends User {
 private String permissionLevel;
  public String getPermissionLevel(){return permissionLevel;} public void setPermissionLevel(String v){permissionLevel=v;}

}
