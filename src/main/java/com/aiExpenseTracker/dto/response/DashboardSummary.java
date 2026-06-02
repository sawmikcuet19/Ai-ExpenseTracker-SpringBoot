package com.aiExpenseTracker.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummary {
    @JsonProperty("incomeThisMonth")
    private BigDecimal incomeThisMonth;

    @JsonProperty("expenseThisMonth")
    private BigDecimal expenseThisMonth;

    private BigDecimal balance;

    @JsonProperty("savingsRate")
    private double savingsRate;

    @JsonProperty("incomeDelta")
    private double incomeDelta;

    @JsonProperty("expenseDelta")
    private double expenseDelta;
}
