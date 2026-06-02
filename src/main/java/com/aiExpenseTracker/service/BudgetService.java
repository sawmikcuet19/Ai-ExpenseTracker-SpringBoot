package com.aiExpenseTracker.service;

import com.aiExpenseTracker.dto.request.BudgetRequest;
import com.aiExpenseTracker.dto.response.BudgetAnalysisResponse;
import com.aiExpenseTracker.dto.response.BudgetResponse;
import com.aiExpenseTracker.model.Budget;
import com.aiExpenseTracker.model.Category;
import com.aiExpenseTracker.model.User;
import com.aiExpenseTracker.exception.AppException;
import com.aiExpenseTracker.repository.BudgetRepository;
import com.aiExpenseTracker.repository.CategoryRepository;
import com.aiExpenseTracker.repository.TransactionRepository;
import com.aiExpenseTracker.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<BudgetResponse> getBudgets(Long userId) {
        List<Object[]> rows = budgetRepository.getBudgetsWithSpent(userId);
        List<BudgetResponse> res = new ArrayList<>();
        for (Object[] row : rows) {
            BudgetResponse r = new BudgetResponse();
            r.setId((Long) row[0]);
            r.setAmount((BigDecimal) row[1]);
            r.setPeriod((String) row[2]);
            r.setStartDate((LocalDate) row[3]);
            r.setCategoryName((String) row[4]);
            r.setCategoryIcon((String) row[5]);
            r.setCategoryColor((String) row[6]);
            r.setSpent((BigDecimal) row[7]);
            r.setCategoryId((Long) row[8]);
            res.add(r);
        }
        return res;
    }

    @Transactional
    public BudgetResponse create(Long userId, BudgetRequest req) {
        if (budgetRepository.existsByUserIdAndCategoryIdAndPeriod(userId, req.getCategoryId(), req.getPeriod())) {
            throw AppException.badRequest("Budget already exists for this category and period");
        }
        Category cat = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> AppException.badRequest("Category not found"));
        User user = userRepository.findById(userId).get();

        Budget budget = new Budget();
        budget.setUser(user);
        budget.setCategory(cat);
        budget.setAmount(req.getAmount());
        budget.setPeriod(req.getPeriod() != null ? req.getPeriod() : "monthly");
        if (req.getStartDate() != null) {
            budget.setStartDate(req.getStartDate());
        } else {
            LocalDate now = LocalDate.now();
            budget.setStartDate(now.withDayOfMonth(1));
        }
        budget = budgetRepository.save(budget);
        return toResponse(budget, BigDecimal.ZERO);
    }

    @Transactional
    public BudgetResponse update(Long id, Long userId, BudgetRequest req) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Budget not found"));
        if (!budget.getUser().getId().equals(userId)) {
            throw AppException.notFound("Budget not found");
        }
        if (req.getAmount() != null) budget.setAmount(req.getAmount());
        if (req.getPeriod() != null) budget.setPeriod(req.getPeriod());
        budget = budgetRepository.save(budget);
        BigDecimal spent = getSpentForBudget(budget);
        return toResponse(budget, spent);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Budget not found"));
        if (!budget.getUser().getId().equals(userId)) {
            throw AppException.notFound("Budget not found");
        }
        budgetRepository.delete(budget);
    }

    @Transactional(readOnly = true)
    public BudgetAnalysisResponse analyzeBudgets(Long userId) {
        List<Object[]> rows = budgetRepository.getBudgetsWithSpent(userId);
        if (rows.isEmpty()) {
            return new BudgetAnalysisResponse(List.of());
        }
        
        User user = userRepository.findById(userId).get();
        String currency = user.getCurrency();
        StringBuilder lines = new StringBuilder();
        
        for (Object[] row : rows) {
            lines.append(String.format("Budget ID %d | Category: %s | Limit: %s%.2f | Spent: %s%.2f\n",
                    (Long) row[0], (String) row[4], currency, (BigDecimal) row[1], currency, (BigDecimal) row[7]));
        }

        try {
            String json = geminiService.analyzeBudgetList(lines.toString(), LocalDate.now().toString());
            return objectMapper.readValue(json, BudgetAnalysisResponse.class);
        } catch (Exception e) {
            log.error("Real AI budget analysis failed: {}", e.getMessage());
            throw new RuntimeException("AI Analysis failed: " + e.getMessage());
        }
    }

    private BigDecimal getSpentForBudget(Budget budget) {
        LocalDate start = budget.getStartDate();
        LocalDate end = "monthly".equals(budget.getPeriod()) ? start.plusMonths(1) : start.plusWeeks(1);
        return transactionRepository.getSpentForBudgetPeriod(
                budget.getUser().getId(), budget.getCategory().getId(), start, end);
    }

    private BudgetResponse toResponse(Budget b, BigDecimal spent) {
        BudgetResponse r = new BudgetResponse();
        r.setId(b.getId());
        r.setCategoryId(b.getCategory().getId());
        r.setAmount(b.getAmount());
        r.setPeriod(b.getPeriod());
        r.setStartDate(b.getStartDate());
        r.setCategoryName(b.getCategory().getName());
        r.setCategoryIcon(b.getCategory().getIcon());
        r.setCategoryColor(b.getCategory().getColor());
        r.setSpent(spent != null ? spent : BigDecimal.ZERO);
        return r;
    }
}
