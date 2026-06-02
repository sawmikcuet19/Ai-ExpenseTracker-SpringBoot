package com.aiExpenseTracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRequest {
    @NotBlank(message = "Name is required", groups = Create.class)
    private String name;

    @NotBlank(message = "Type is required", groups = Create.class)
    @Pattern(regexp = "^(income|expense)$", message = "Type must be income or expense", groups = Create.class)
    private String type;

    private String icon;
    private String color;

    // Validation groups
    public interface Create {}
    public interface Update {}
}
