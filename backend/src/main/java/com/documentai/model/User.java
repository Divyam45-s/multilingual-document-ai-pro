package com.documentai.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false, unique=true) public String email;
 @Column(nullable=false) public String password;
 @Column(nullable=false) public String name;
 @Column(nullable=false) public String role="USER";
 @Column(nullable=false) public boolean enabled=true;
 public Instant createdAt=Instant.now();
 public User() {}
}
