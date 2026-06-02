package com.aiExpenseTracker.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private BigDecimal amount;
    private String type;
    private String description;
    private String notes;

    @JsonProperty("transaction_date")
    private LocalDate transactionDate;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("category_id")
    private Long categoryId;

    @JsonProperty("category_name")
    private String categoryName;

    @JsonProperty("category_icon")
    private String categoryIcon;

    @JsonProperty("category_color")
    private String categoryColor;
}
