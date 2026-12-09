package com.example.coursemanagementsystem.controller;

import com.example.coursemanagementsystem.dto.requestDto.ChangeRoleRequest;
import com.example.coursemanagementsystem.dto.requestDto.LoginRequest;
import com.example.coursemanagementsystem.dto.requestDto.RegisterRequest;
import com.example.coursemanagementsystem.dto.responseDto.ApiResponse;
import com.example.coursemanagementsystem.dto.responseDto.AuthResponse;
import com.example.coursemanagementsystem.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registered successfully", authService.register(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Login successful", authService.login(request)));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<ApiResponse<Void>> changeRole(
            @PathVariable Long id,
            @Valid @RequestBody ChangeRoleRequest request,
            Authentication authentication) {
        authService.changeRole(id, request.getRole(), authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Role changed", null));
    }
}
