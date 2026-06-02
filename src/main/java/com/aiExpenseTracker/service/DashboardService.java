package com.aiExpenseTracker.service;

import com.aiExpenseTracker.dto.response.CategoryBreakdown;
import com.aiExpenseTracker.dto.response.DashboardSummary;
import com.aiExpenseTracker.dto.response.MonthlyTrendResponse;
import com.aiExpenseTracker.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Import Transactional

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public DashboardSummary getSummary(Long userId) {
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate startOfPrevMonth = startOfMonth.minusMonths(1);

        List<Object[]> rows = transactionRepository.getSummaryNumbers(userId, startOfMonth, startOfPrevMonth);
        Object[] row = rows.get(0);
        
        BigDecimal incomeThis = toBigDecimal(row[0]);
        BigDecimal expenseThis = toBigDecimal(row[1]);
        BigDecimal incomeLast = toBigDecimal(row[2]);
        BigDecimal expenseLast = toBigDecimal(row[3]);

        double incomeDelta = pctChange(incomeThis, incomeLast);
        double expenseDelta = pctChange(expenseThis, expenseLast);
        BigDecimal balance = incomeThis.subtract(expenseThis);
        double savingsRate = incomeThis.doubleValue() > 0
                ? (balance.doubleValue() / incomeThis.doubleValue()) * 100
                : 0;

        DashboardSummary summary = new DashboardSummary();
        summary.setIncomeThisMonth(incomeThis);
        summary.setExpenseThisMonth(expenseThis);
        summary.setBalance(balance);
        summary.setSavingsRate(savingsRate);
        summary.setIncomeDelta(incomeDelta);
        summary.setExpenseDelta(expenseDelta);
        return summary;
    }

    @Transactional(readOnly = true)
    public List<CategoryBreakdown> getCategoryBreakdown(Long userId) {
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        List<Object[]> rows = transactionRepository.getCategoryBreakdownRaw(userId, startOfMonth);
        return rows.stream().map(row -> new CategoryBreakdown(
                ((Number) row[0]).longValue(), // Robust long conversion
                (String) row[1],
                (String) row[2],
                (String) row[3],
                toBigDecimal(row[4]),
                ((Number) row[5]).longValue()
        )).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MonthlyTrendResponse> getMonthlyTrend(Long userId) {
        LocalDate since = LocalDate.now().minusMonths(5).withDayOfMonth(1);
        List<Object[]> rows = transactionRepository.getMonthlyTrendRaw(userId, since);
        return rows.stream().map(row -> new MonthlyTrendResponse(
                (String) row[0],
                toBigDecimal(row[1]),
                toBigDecimal(row[2])
        )).collect(Collectors.toList());
    }

    private BigDecimal toBigDecimal(Object obj) {
        if (obj == null) return BigDecimal.ZERO;
        if (obj instanceof BigDecimal) return (BigDecimal) obj;
        if (obj instanceof Number) return new BigDecimal(obj.toString());
        return BigDecimal.ZERO;
    }

    private double pctChange(BigDecimal current, BigDecimal previous) {
        if (previous.compareTo(BigDecimal.ZERO) == 0) {
            return current.compareTo(BigDecimal.ZERO) == 0 ? 0 : 100.0;
        }
        return ((current.doubleValue() - previous.doubleValue()) / previous.doubleValue()) * 100;
    }
}
