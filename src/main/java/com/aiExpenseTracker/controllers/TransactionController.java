package com.aiExpenseTracker.controllers;

import com.aiExpenseTracker.dto.request.TransactionRequest;
import com.aiExpenseTracker.dto.response.TransactionAnalysisResponse;
import com.aiExpenseTracker.dto.response.TransactionResponse;
import com.aiExpenseTracker.dto.response.MessageResponse;
import com.aiExpenseTracker.exception.AppException;
import com.aiExpenseTracker.service.TransactionService;
import com.aiExpenseTracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Validated
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;

    @GetMapping
    public List<TransactionResponse> getAll(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "50") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        Long userId = userService.getAuthenticatedUserId();
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
        return transactionService.getTransactions(userId, start, end, categoryId, type, search, limit, offset);
    }

    @GetMapping("/{id}")
    public TransactionResponse getById(@PathVariable Long id) {
        return transactionService.getById(id, userService.getAuthenticatedUserId());
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> create(@Validated(TransactionRequest.Create.class) @RequestBody TransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.create(userService.getAuthenticatedUserId(), request));
    }

    @PutMapping("/{id}")
    public TransactionResponse update(@PathVariable Long id,
                                      @Validated(TransactionRequest.Update.class) @RequestBody TransactionRequest request) {
        return transactionService.update(id, userService.getAuthenticatedUserId(), request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        transactionService.delete(id, userService.getAuthenticatedUserId());
        return new MessageResponse("Transaction deleted");
    }

    @PostMapping("/analyze")
    public TransactionAnalysisResponse analyze(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("transactionIds");
        if (ids == null || ids.isEmpty()) {
            throw AppException.badRequest("transactionIds array is required");
        }
        return transactionService.analyze(ids, userService.getAuthenticatedUserId());
    }
}
