package com.aiExpenseTracker.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetAnalysisResponse {
    private List<BudgetAnalysisItem> analyses;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BudgetAnalysisItem {
        @JsonProperty("budgetId")
        private Long budgetId;
        private String status;
        private String message;
    }
}
