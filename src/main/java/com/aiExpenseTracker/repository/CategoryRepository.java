package com.aiExpenseTracker.repository;

import com.aiExpenseTracker.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUserIdOrderByTypeAscNameAsc(Long userId);
    boolean existsByUserIdAndNameAndType(Long userId, String name, String type);
}
