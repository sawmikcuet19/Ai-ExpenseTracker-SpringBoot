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
public class BudgetRequest {
    @NotNull(message = "Category ID is required", groups = Create.class)
    private Long categoryId;

    @NotNull(message = "Amount is required", groups = Create.class)
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be positive", groups = {Create.class, Update.class})
    private BigDecimal amount;

    @Pattern(regexp = "^(monthly|weekly)$", message = "Period must be monthly or weekly", groups = {Create.class, Update.class})
    private String period = "monthly";

    private LocalDate startDate;

    // Validation groups
    public interface Create {}
    public interface Update {}
}
