package com.aiExpenseTracker.repository;

import com.aiExpenseTracker.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserId(Long userId);

    @Query("SELECT b.id AS budgetId, b.amount AS budgetAmount, b.period AS period, b.startDate AS startDate, " +
           "c.name AS categoryName, c.icon AS categoryIcon, c.color AS categoryColor, " +
           "COALESCE(SUM(t.amount), 0) AS spent, c.id AS categoryId " +
           "FROM Budget b JOIN b.category c " +
           "LEFT JOIN Transaction t ON t.category.id = b.category.id AND t.user.id = b.user.id AND t.type = 'expense' " +
           "AND ((b.period = 'monthly' AND t.transactionDate >= function('date_trunc', 'month', CURRENT_DATE)) " +
           "     OR (b.period = 'weekly' AND t.transactionDate >= function('date_trunc', 'week', CURRENT_DATE))) " +
           "WHERE b.user.id = :userId " +
           "GROUP BY b.id, c.id, c.name, c.icon, c.color " +
           "ORDER BY c.name")
    List<Object[]> getBudgetsWithSpent(@Param("userId") Long userId);

    boolean existsByUserIdAndCategoryIdAndPeriod(Long userId, Long categoryId, String period);
}
