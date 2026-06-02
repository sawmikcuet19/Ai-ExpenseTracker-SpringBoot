package com.aiExpenseTracker.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {
    private Long categoryId;

    @NotNull(message = "Amount is required", groups = Create.class)
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be positive", groups = {Create.class, Update.class})
    private BigDecimal amount;

    @NotBlank(message = "Type is required", groups = Create.class)
    @Pattern(regexp = "^(income|expense)$", message = "Type must be income or expense", groups = {Create.class, Update.class})
    private String type;

    private String description;
    private String notes;

    @NotNull(message = "Transaction date is required", groups = Create.class)
    private LocalDate transactionDate;

    // Validation groups
    public interface Create {}
    public interface Update {}
}
