package com.aiExpenseTracker.service;

import com.aiExpenseTracker.dto.request.CategoryRequest;
import com.aiExpenseTracker.dto.response.CategoryResponse;
import com.aiExpenseTracker.model.Category;
import com.aiExpenseTracker.model.User;
import com.aiExpenseTracker.exception.AppException;
import com.aiExpenseTracker.repository.CategoryRepository;
import com.aiExpenseTracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public List<CategoryResponse> getAll(Long userId) {
        return categoryRepository.findByUserIdOrderByTypeAscNameAsc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public CategoryResponse create(Long userId, CategoryRequest req) {
        if (categoryRepository.existsByUserIdAndNameAndType(userId, req.getName(), req.getType())) {
            throw AppException.badRequest("Category with this name already exists");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("User not found"));
        
        Category cat = new Category();
        cat.setUser(user);
        cat.setName(req.getName());
        cat.setType(req.getType());
        cat.setIcon(req.getIcon());
        cat.setColor(req.getColor());
        cat.setDefault(false);
        cat = categoryRepository.save(cat);
        return toResponse(cat);
    }

    @Transactional
    public CategoryResponse update(Long categoryId, Long userId, CategoryRequest req) {
        Category cat = categoryRepository.findById(categoryId)
                .orElseThrow(() -> AppException.notFound("Category not found"));
        // Ensure user owns category
        if (!cat.getUser().getId().equals(userId)) {
            throw AppException.notFound("Category not found");
        }
        
        // Prevent duplicate names on update
        if (req.getName() != null && !req.getName().equals(cat.getName())) {
            if (categoryRepository.existsByUserIdAndNameAndType(userId, req.getName(), cat.getType())) {
                throw AppException.badRequest("Category with this name already exists");
            }
            cat.setName(req.getName());
        }
        
        if (req.getIcon() != null) cat.setIcon(req.getIcon());
        if (req.getColor() != null) cat.setColor(req.getColor());
        cat = categoryRepository.save(cat);
        return toResponse(cat);
    }

    @Transactional
    public void delete(Long categoryId, Long userId) {
        Category cat = categoryRepository.findById(categoryId)
                .orElseThrow(() -> AppException.notFound("Category not found"));
        if (!cat.getUser().getId().equals(userId)) {
            throw AppException.notFound("Category not found");
        }
        categoryRepository.delete(cat);
    }

    private CategoryResponse toResponse(Category cat) {
        CategoryResponse res = new CategoryResponse();
        res.setId(cat.getId());
        res.setName(cat.getName());
        res.setType(cat.getType());
        res.setIcon(cat.getIcon());
        res.setColor(cat.getColor());
        res.setDefault(cat.isDefault());
        res.setCreatedAt(cat.getCreatedAt());
        return res;
    }
}
