package com.aiExpenseTracker.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyTrendResponse {
    private String month;
    private BigDecimal income;
    private BigDecimal expense;
}
