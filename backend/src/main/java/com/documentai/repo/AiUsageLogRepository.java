package com.documentai.repo;
import com.documentai.model.AiUsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AiUsageLogRepository extends JpaRepository<AiUsageLog,Long> {
 long count();
 long countBySuccessful(boolean successful);
}
