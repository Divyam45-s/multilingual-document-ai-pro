package com.documentai.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="activity_logs")
public class ActivityLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String actorEmail;
 public String action;
 public String detail;
 public Instant createdAt=Instant.now();
 public ActivityLog() {}
 public ActivityLog(String actorEmail,String action,String detail){this.actorEmail=actorEmail;this.action=action;this.detail=detail;}
}
