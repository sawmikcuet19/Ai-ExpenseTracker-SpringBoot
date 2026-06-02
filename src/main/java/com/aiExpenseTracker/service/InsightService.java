package com.aiExpenseTracker.service;

import com.aiExpenseTracker.dto.response.InsightResponse;
import com.aiExpenseTracker.model.AIInsight;
import com.aiExpenseTracker.model.Budget;
import com.aiExpenseTracker.model.User;
import com.aiExpenseTracker.exception.AppException;
import com.aiExpenseTracker.repository.AIInsightRepository;
import com.aiExpenseTracker.repository.TransactionRepository;
import com.aiExpenseTracker.repository.UserRepository;
import com.aiExpenseTracker.repository.BudgetRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InsightService {

    private final AIInsightRepository insightRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<InsightResponse> getAll(Long userId) {
        return insightRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public InsightResponse generate(Long userId, String type, Long categoryId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("User not found"));
        String currency = user.getCurrency();
        
        AIInsight insight = new AIInsight();
        insight.setUser(user);
        insight.setInsightType(type);
        
        String contentJsonString;

        switch (type) {
            case "monthly_summary" -> contentJsonString = generateMonthlySummary(userId, currency);
            case "savings_tips" -> contentJsonString = generateSavingsTips(userId, currency);
            case "budget_alert" -> {
                if (categoryId == null) throw AppException.badRequest("categoryId is required for budget_alert");
                contentJsonString = generateBudgetAlert(userId, categoryId, currency);
            }
            default -> throw AppException.badRequest("Unknown insight type");
        }

        try {
            insight.setContentJson(objectMapper.readTree(contentJsonString));
        } catch (Exception e) {
            throw AppException.internal("Failed to parse AI response: " + e.getMessage());
        }

        if (type.equals("monthly_summary")) {
            LocalDate now = LocalDate.now();
            insight.setPeriodStart(now.withDayOfMonth(1));
            insight.setPeriodEnd(now);
        }
        
        insight = insightRepository.save(insight);
        return toResponse(insight);
    }

    private String generateMonthlySummary(Long userId, String currency) {
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        List<Object[]> breakdownRows = transactionRepository.getCurrentMonthExpenseBreakdown(userId, startOfMonth);
        StringBuilder breakdownText = new StringBuilder();
        double totalExpense = 0;
        for (Object[] row : breakdownRows) {
            String cat = (String) row[0];
            BigDecimal amt = toBigDecimal(row[1]);
            breakdownText.append(String.format("- %s: %s %.2f\n", cat, currency, amt));
            totalExpense += amt.doubleValue();
        }
        if (breakdownText.isEmpty()) breakdownText.append("- No expenses recorded yet");

        List<Object[]> sumRow = transactionRepository.getSummaryNumbers(userId, startOfMonth, startOfMonth.minusMonths(1));
        double totalIncome = toBigDecimal(sumRow.get(0)[0]).doubleValue();
        double savingsRate = totalIncome > 0 ? ((totalIncome - totalExpense) / totalIncome) * 100 : 0;

        List<Object[]> trendRows = transactionRepository.getPreviousMonthsTrend(
                userId, startOfMonth.minusMonths(3), startOfMonth);
        StringBuilder trendText = new StringBuilder();
        for (Object[] row : trendRows) {
            trendText.append(String.format("- %s: Income %s %.2f, Expenses %s %.2f\n",
                    row[0], currency, toBigDecimal(row[1]).doubleValue(),
                    currency, toBigDecimal(row[2]).doubleValue()));
        }
        if (trendText.isEmpty()) trendText.append("- No previous month data available");

        return geminiService.generateMonthlyInsight(totalIncome, totalExpense,
                savingsRate, breakdownText.toString(), trendText.toString(), currency);
    }

    private String generateSavingsTips(Long userId, String currency) {
        LocalDate since = LocalDate.now().minusDays(30);
        List<Object[]> top = transactionRepository.getTopSpendingCategories(userId, since);
        StringBuilder catText = new StringBuilder();
        for (Object[] row : top) {
            catText.append(String.format("- %s: %s %.2f across %d transactions\n",
                    row[0], currency, toBigDecimal(row[1]).doubleValue(), ((Number) row[2]).longValue()));
        }
        if (catText.isEmpty()) catText.append("- No spending data available");

        BigDecimal income = toBigDecimal(transactionRepository.getSummaryNumbers(userId, since, since.minusMonths(1)).get(0)[0]);
        return geminiService.generateSavingsTips(catText.toString(), income.doubleValue(), currency);
    }

    private String generateBudgetAlert(Long userId, Long categoryId, String currency) {
        List<Budget> userBudgets = budgetRepository.findByUserId(userId);
        Budget b = userBudgets.stream()
                .filter(budget -> budget.getCategory().getId().equals(categoryId))
                .findFirst()
                .orElseThrow(() -> AppException.notFound("Budget not found for category"));

        BigDecimal spent = getSpentForBudget(b);
        LocalDate now = LocalDate.now();
        int daysInto = now.getDayOfMonth();
        int totalDays = now.lengthOfMonth();
        return geminiService.generateBudgetAlert(
                b.getCategory().getName(), b.getAmount().doubleValue(),
                spent.doubleValue(), daysInto, totalDays, currency);
    }

    private BigDecimal getSpentForBudget(Budget b) {
        LocalDate start = b.getStartDate();
        LocalDate end = "monthly".equals(b.getPeriod()) ? start.plusMonths(1) : start.plusWeeks(1);
        return transactionRepository.getSpentForBudgetPeriod(b.getUser().getId(), b.getCategory().getId(), start, end);
    }

    private BigDecimal toBigDecimal(Object obj) {
        if (obj == null) return BigDecimal.ZERO;
        if (obj instanceof BigDecimal) return (BigDecimal) obj;
        if (obj instanceof Number) return new BigDecimal(obj.toString());
        return BigDecimal.ZERO;
    }

    private InsightResponse toResponse(AIInsight ins) {
        InsightResponse r = new InsightResponse();
        r.setId(ins.getId());
        r.setInsightType(ins.getInsightType());
        r.setPeriodStart(ins.getPeriodStart());
        r.setPeriodEnd(ins.getPeriodEnd());
        r.setContentJson(ins.getContentJson());
        r.setCreatedAt(ins.getCreatedAt());
        return r;
    }
}
