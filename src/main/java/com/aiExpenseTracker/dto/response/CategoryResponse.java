package com.aiExpenseTracker.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    private Long id;
    private String name;
    private String type;
    private String icon;
    private String color;

    @JsonProperty("is_default")
    private boolean isDefault;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
