package com.example.coursemanagementsystem.service;

import com.example.coursemanagementsystem.dto.requestDto.LoginRequest;
import com.example.coursemanagementsystem.dto.requestDto.RegisterRequest;
import com.example.coursemanagementsystem.dto.responseDto.AuthResponse;
import com.example.coursemanagementsystem.enums.Role;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    void changeRole(Long userId, Role role, String adminEmail);
}
