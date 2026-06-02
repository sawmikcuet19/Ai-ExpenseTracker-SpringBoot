package com.aiExpenseTracker.service;

import com.aiExpenseTracker.dto.request.LoginRequest;
import com.aiExpenseTracker.dto.request.RegisterRequest;
import com.aiExpenseTracker.dto.response.AuthResponse;
import com.aiExpenseTracker.dto.response.UserResponse;
import com.aiExpenseTracker.model.Category;
import com.aiExpenseTracker.model.User;
import com.aiExpenseTracker.exception.AppException;
import com.aiExpenseTracker.repository.UserRepository;
import com.aiExpenseTracker.repository.CategoryRepository;
import com.aiExpenseTracker.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;   // for seeding default categories
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    private static final List<String[]> DEFAULT_CATEGORIES = List.of(
            // Income
            new String[]{"Salary", "income", "briefcase", "#10B981"},
            new String[]{"Freelance", "income", "laptop", "#22C55E"},
            new String[]{"Investments", "income", "trending-up", "#14B8A6"},
            new String[]{"Gifts", "income", "gift", "#06B6D4"},
            new String[]{"Other Income", "income", "plus-circle", "#0EA5E9"},
            // Expense
            new String[]{"Food & Dining", "expense", "utensils", "#F59E0B"},
            new String[]{"Groceries", "expense", "shopping-cart", "#EAB308"},
            new String[]{"Transportation", "expense", "car", "#EF4444"},
            new String[]{"Rent", "expense", "home", "#F43F5E"},
            new String[]{"Utilities", "expense", "zap", "#EC4899"},
            new String[]{"Entertainment", "expense", "film", "#8B5CF6"},
            new String[]{"Shopping", "expense", "shopping-bag", "#A855F7"},
            new String[]{"Healthcare", "expense", "heart", "#3B82F6"},
            new String[]{"Education", "expense", "book-open", "#6366F1"},
            new String[]{"Travel", "expense", "plane", "#F97316"},
            new String[]{"Personal Care", "expense", "sparkles", "#0D9488"},
            new String[]{"Other Expense", "expense", "more-horizontal", "#64748B"}
    );

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw AppException.badRequest("Email already registered");
        }
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setCurrency(req.getCurrency() != null ? req.getCurrency() : "USD");
        user = userRepository.save(user);

        // Insert default categories
        for (String[] def : DEFAULT_CATEGORIES) {
            Category cat = new Category();
            cat.setUser(user);
            cat.setName(def[0]);
            cat.setType(def[1]);
            cat.setIcon(def[2]);
            cat.setColor(def[3]);
            cat.setDefault(true);
            categoryRepository.save(cat);
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(toUserResponse(user), token);
    }

    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> AppException.badRequest("Invalid credentials"));
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw AppException.badRequest("Invalid credentials");
        }
        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(toUserResponse(user), token);
    }

    public UserResponse getMe(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("User not found"));
        return toUserResponse(user);
    }

    @Transactional
    public UserResponse updateUser(Long userId, com.aiExpenseTracker.dto.request.UpdateUserRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> AppException.notFound("User not found"));
        if (req.getName() != null && !req.getName().isBlank()) {
            user.setName(req.getName());
        }
        if (req.getCurrency() != null && !req.getCurrency().isBlank()) {
            user.setCurrency(req.getCurrency());
        }
        user = userRepository.save(user);
        return toUserResponse(user);
    }

    private UserResponse toUserResponse(User user) {
        UserResponse res = new UserResponse();
        res.setId(user.getId());
        res.setName(user.getName());
        res.setEmail(user.getEmail());
        res.setCurrency(user.getCurrency());
        res.setCreatedAt(user.getCreatedAt());
        return res;
    }
}
