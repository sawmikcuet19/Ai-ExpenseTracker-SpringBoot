package com.aiExpenseTracker.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetResponse {
    private Long id;

    @JsonProperty("category_id")
    private Long categoryId;

    private BigDecimal amount;
    private String period;

    @JsonProperty("start_date")
    private LocalDate startDate;

    @JsonProperty("category_name")
    private String categoryName;

    @JsonProperty("category_icon")
    private String categoryIcon;

    @JsonProperty("category_color")
    private String categoryColor;

    private BigDecimal spent;
}
