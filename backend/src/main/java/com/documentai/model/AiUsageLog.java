package com.documentai.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="ai_usage_logs")
public class AiUsageLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String userEmail;
 public String operation;
 public String model;
 public boolean successful;
 public Instant createdAt=Instant.now();
 public AiUsageLog() {}
 public AiUsageLog(String u,String o,String m,boolean s){userEmail=u;operation=o;model=m;successful=s;}
}
