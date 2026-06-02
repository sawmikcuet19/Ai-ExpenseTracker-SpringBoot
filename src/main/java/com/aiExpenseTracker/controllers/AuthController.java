package com.aiExpenseTracker.controllers;

import com.aiExpenseTracker.dto.request.LoginRequest;
import com.aiExpenseTracker.dto.request.RegisterRequest;
import com.aiExpenseTracker.dto.request.UpdateUserRequest;
import com.aiExpenseTracker.dto.response.AuthResponse;
import com.aiExpenseTracker.dto.response.UserResponse;
import com.aiExpenseTracker.service.AuthService;
import com.aiExpenseTracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMe() {
        Long userId = userService.getAuthenticatedUserId();
        return ResponseEntity.ok(authService.getMe(userId));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMe(@RequestBody UpdateUserRequest request) {
        Long userId = userService.getAuthenticatedUserId();
        return ResponseEntity.ok(authService.updateUser(userId, request));
    }
}
