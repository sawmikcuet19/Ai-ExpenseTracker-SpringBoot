package com.aiExpenseTracker.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryBreakdown {
    @JsonProperty("category_id")
    private Long categoryId;

    @JsonProperty("category_name")
    private String categoryName;

    @JsonProperty("category_icon")
    private String categoryIcon;

    @JsonProperty("category_color")
    private String categoryColor;

    private BigDecimal total;

    @JsonProperty("transaction_count")
    private Long transactionCount;
}
