package com.aiExpenseTracker.controllers;

import com.aiExpenseTracker.dto.request.InsightRequest;
import com.aiExpenseTracker.dto.response.InsightResponse;
import com.aiExpenseTracker.service.InsightService;
import com.aiExpenseTracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insights")
@RequiredArgsConstructor
public class InsightController {

    private final InsightService insightService;
    private final UserService userService;

    @GetMapping
    public List<InsightResponse> getAll() {
        return insightService.getAll(userService.getAuthenticatedUserId());
    }

    @PostMapping("/generate")
    public ResponseEntity<InsightResponse> generate(@Valid @RequestBody InsightRequest request) {
        InsightResponse response = insightService.generate(userService.getAuthenticatedUserId(), request.getType(), request.getCategoryId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
