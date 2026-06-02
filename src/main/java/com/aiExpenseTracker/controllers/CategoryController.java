package com.aiExpenseTracker.controllers;

import com.aiExpenseTracker.dto.request.CategoryRequest;
import com.aiExpenseTracker.dto.response.CategoryResponse;
import com.aiExpenseTracker.dto.response.MessageResponse;
import com.aiExpenseTracker.service.CategoryService;
import com.aiExpenseTracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Validated
public class CategoryController {

    private final CategoryService categoryService;
    private final UserService userService;

    @GetMapping
    public List<CategoryResponse> getAll() {
        return categoryService.getAll(userService.getAuthenticatedUserId());
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Validated(CategoryRequest.Create.class) @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.create(userService.getAuthenticatedUserId(), request));
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable Long id,
                                   @Validated(CategoryRequest.Update.class) @RequestBody CategoryRequest request) {
        return categoryService.update(id, userService.getAuthenticatedUserId(), request);
    }

    @DeleteMapping("/{id}")
    public MessageResponse delete(@PathVariable Long id) {
        categoryService.delete(id, userService.getAuthenticatedUserId());
        return new MessageResponse("Category deleted");
    }
}
