package com.documentai.repo;
import com.documentai.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DocumentRepository extends JpaRepository<Document,Long> {
 List<Document> findByOwnerEmailOrderByCreatedAtDesc(String email);
 long countByOwnerEmail(String email);
}
