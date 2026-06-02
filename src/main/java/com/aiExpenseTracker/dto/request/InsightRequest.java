package com.aiExpenseTracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsightRequest {
    @NotBlank(message = "Insight type is required")
    private String type;   // monthly_summary, savings_tips, budget_alert

    private Long categoryId; // required for budget_alert
}
