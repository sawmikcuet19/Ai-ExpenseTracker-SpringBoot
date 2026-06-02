package com.aiExpenseTracker.repository;

import com.aiExpenseTracker.model.Transaction;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t LEFT JOIN FETCH t.category c " +
           "WHERE t.user.id = :userId " +
           "AND (cast(:startDate as date) IS NULL OR t.transactionDate >= :startDate) " +
           "AND (cast(:endDate as date) IS NULL OR t.transactionDate <= :endDate) " +
           "AND (:categoryId IS NULL OR c.id = :categoryId) " +
           "AND (:type IS NULL OR t.type = :type) " +
           "AND (:search IS NULL OR (lower(cast(t.description as string)) LIKE lower(concat('%', cast(:search as string), '%')) " +
           "OR lower(cast(t.notes as string)) LIKE lower(concat('%', cast(:search as string), '%')))) " +
           "ORDER BY t.transactionDate DESC, t.id DESC")
    List<Transaction> findFilteredTransactions(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("categoryId") Long categoryId,
            @Param("type") String type,
            @Param("search") String search,
            Pageable pageable);

    @Query("SELECT " +
           "COALESCE(SUM(CASE WHEN t.type = 'income' AND t.transactionDate >= :startOfMonth THEN t.amount ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN t.type = 'expense' AND t.transactionDate >= :startOfMonth THEN t.amount ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN t.type = 'income' AND t.transactionDate >= :startOfPrevMonth AND t.transactionDate < :startOfMonth THEN t.amount ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN t.type = 'expense' AND t.transactionDate >= :startOfPrevMonth AND t.transactionDate < :startOfMonth THEN t.amount ELSE 0 END), 0) " +
           "FROM Transaction t " +
           "WHERE t.user.id = :userId")
    List<Object[]> getSummaryNumbers(
            @Param("userId") Long userId,
            @Param("startOfMonth") LocalDate startOfMonth,
            @Param("startOfPrevMonth") LocalDate startOfPrevMonth);

    @Query("SELECT c.id, c.name, c.icon, c.color, COALESCE(SUM(t.amount), 0), COUNT(t.id) " +
           "FROM Transaction t JOIN t.category c " +
           "WHERE t.user.id = :userId AND t.type = 'expense' " +
           "AND t.transactionDate >= :startOfMonth " +
           "GROUP BY c.id, c.name, c.icon, c.color " +
           "ORDER BY SUM(t.amount) DESC")
    List<Object[]> getCategoryBreakdownRaw(
            @Param("userId") Long userId,
            @Param("startOfMonth") LocalDate startOfMonth);

    @Query("SELECT function('to_char', function('date_trunc', 'month', t.transactionDate), 'YYYY-MM'), " +
           "COALESCE(SUM(CASE WHEN t.type = 'income' THEN t.amount ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN t.type = 'expense' THEN t.amount ELSE 0 END), 0) " +
           "FROM Transaction t " +
           "WHERE t.user.id = :userId AND t.transactionDate >= :sinceDate " +
           "GROUP BY function('date_trunc', 'month', t.transactionDate) " +
           "ORDER BY function('date_trunc', 'month', t.transactionDate)")
    List<Object[]> getMonthlyTrendRaw(
            @Param("userId") Long userId,
            @Param("sinceDate") LocalDate sinceDate);

    @Query("SELECT c.name AS category, SUM(t.amount) AS amount " +
           "FROM Transaction t JOIN t.category c " +
           "WHERE t.user.id = :userId AND t.type = 'expense' " +
           "AND t.transactionDate >= :startOfMonth " +
           "GROUP BY c.name ORDER BY amount DESC")
    List<Object[]> getCurrentMonthExpenseBreakdown(
            @Param("userId") Long userId,
            @Param("startOfMonth") LocalDate startOfMonth);

    @Query("SELECT function('to_char', function('date_trunc', 'month', t.transactionDate), 'YYYY-MM') AS month, " +
           "COALESCE(SUM(CASE WHEN t.type = 'income' THEN t.amount ELSE 0 END), 0) AS income, " +
           "COALESCE(SUM(CASE WHEN t.type = 'expense' THEN t.amount ELSE 0 END), 0) AS expenses " +
           "FROM Transaction t " +
           "WHERE t.user.id = :userId " +
           "AND t.transactionDate >= :sinceDate AND t.transactionDate < :currentMonthStart " +
           "GROUP BY function('date_trunc', 'month', t.transactionDate) " +
           "ORDER BY month")
    List<Object[]> getPreviousMonthsTrend(
            @Param("userId") Long userId,
            @Param("sinceDate") LocalDate sinceDate,
            @Param("currentMonthStart") LocalDate currentMonthStart);

    @Query("SELECT c.name AS category, SUM(t.amount) AS amount, COUNT(t.id) AS count " +
           "FROM Transaction t JOIN t.category c " +
           "WHERE t.user.id = :userId AND t.type = 'expense' " +
           "AND t.transactionDate >= :sinceDate " +
           "GROUP BY c.name ORDER BY amount DESC")
    List<Object[]> getTopSpendingCategories(
            @Param("userId") Long userId,
            @Param("sinceDate") LocalDate sinceDate);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user.id = :userId AND t.category.id = :categoryId " +
           "AND t.type = 'expense' " +
           "AND t.transactionDate >= :periodStart " +
           "AND t.transactionDate < :periodEnd")
    BigDecimal getSpentForBudgetPeriod(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId,
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd);
}
