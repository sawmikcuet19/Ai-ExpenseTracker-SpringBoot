package com.aiExpenseTracker.repository;

import com.aiExpenseTracker.model.AIInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AIInsightRepository extends JpaRepository<AIInsight, Long> {
    List<AIInsight> findByUserIdOrderByCreatedAtDesc(Long userId);
}
