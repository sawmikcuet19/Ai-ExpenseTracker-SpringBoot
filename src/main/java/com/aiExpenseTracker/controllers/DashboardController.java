package com.aiExpenseTracker.controllers;

import com.aiExpenseTracker.dto.response.CategoryBreakdown;
import com.aiExpenseTracker.dto.response.DashboardSummary;
import com.aiExpenseTracker.dto.response.MonthlyTrendResponse;
import com.aiExpenseTracker.service.DashboardService;
import com.aiExpenseTracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserService userService;

    @GetMapping("/summary")
    public DashboardSummary getSummary() {
        return dashboardService.getSummary(userService.getAuthenticatedUserId());
    }

    @GetMapping("/category-breakdown")
    public List<CategoryBreakdown> getCategoryBreakdown() {
        return dashboardService.getCategoryBreakdown(userService.getAuthenticatedUserId());
    }

    @GetMapping("/monthly-trend")
    public List<MonthlyTrendResponse> getMonthlyTrend() {
        return dashboardService.getMonthlyTrend(userService.getAuthenticatedUserId());
    }
}
