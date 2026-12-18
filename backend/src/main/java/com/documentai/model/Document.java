package com.documentai.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="documents")
public class Document {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public User owner;
 @Column(nullable=false) public String originalName;
 @Column(nullable=false) public String storedName;
 public String contentType;
 public long sizeBytes;
 @Lob @Column(columnDefinition="LONGTEXT") public String extractedText;
 public String status="UPLOADED";
 public Instant createdAt=Instant.now();
 public Document() {}
}
