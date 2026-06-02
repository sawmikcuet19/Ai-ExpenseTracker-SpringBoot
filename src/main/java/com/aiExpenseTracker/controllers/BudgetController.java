package com.aiExpenseTracker.controllers;

import com.aiExpenseTracker.dto.request.BudgetRequest;
import com.aiExpenseTracker.dto.response.BudgetAnalysisResponse;
import com.aiExpenseTracker.dto.response.BudgetResponse;
import com.aiExpenseTracker.dto.response.MessageResponse;
import com.aiExpenseTracker.service.BudgetService;
import com.aiExpenseTracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
@Validated
public class BudgetController {

    private final BudgetService budgetService;
    private final UserService userService;

    @GetMapping
    public List<BudgetResponse> getAll() {
        return budgetService.getBudgets(userService.getAuthenticatedUserId());
    }

    @PostMapping
    public ResponseEntity<BudgetResponse> create(@Validated(BudgetRequest.Create.class) @RequestBody BudgetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(budgetService.create(userService.getAuthenticatedUserId(), request));
    }

    @PutMapping("/{id}")
    public BudgetResponse update(@PathVariable Long id,
                                 @Validated(BudgetRequest.Update.class) @RequestBody BudgetRequest request) {
        return budgetService.update(id, userService.getAuthenticatedUserId(), request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        budgetService.delete(id, userService.getAuthenticatedUserId());
        return new MessageResponse("Budget deleted");
    }

    @PostMapping("/analyze")
    public BudgetAnalysisResponse analyze() {
        return budgetService.analyzeBudgets(userService.getAuthenticatedUserId());
    }
}
