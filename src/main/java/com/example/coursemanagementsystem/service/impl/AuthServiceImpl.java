package com.example.coursemanagementsystem.service.impl;

import com.example.coursemanagementsystem.dto.requestDto.LoginRequest;
import com.example.coursemanagementsystem.dto.requestDto.RegisterRequest;
import com.example.coursemanagementsystem.dto.responseDto.AuthResponse;
import com.example.coursemanagementsystem.entity.UserEntity;
import com.example.coursemanagementsystem.enums.Role;
import com.example.coursemanagementsystem.exception.BusinessException;
import com.example.coursemanagementsystem.exception.DuplicateResourceException;
import com.example.coursemanagementsystem.exception.ResourceNotFoundException;
import com.example.coursemanagementsystem.repository.UserRepository;
import com.example.coursemanagementsystem.service.AuthService;
import com.example.coursemanagementsystem.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }

        UserEntity user = new UserEntity();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);

        UserEntity saved = userRepository.save(user);
        log.info("User registered: {}", saved.getEmail());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        log.info("User logged in: {}", user.getEmail());
        return toResponse(user);
    }

    private AuthResponse toResponse(UserEntity user) {
        return new AuthResponse(jwtService.generateToken(user), "Bearer", user.getEmail(), user.getRole());
    }

    @Override
    @Transactional
    public void changeRole(Long userId, Role role, String adminEmail) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getEmail().equals(adminEmail)) {
            throw new BusinessException("You cannot change your own role");
        }

        user.setRole(role);
        userRepository.save(user);
        log.info("Role of user {} changed to {} by {}", userId, role, adminEmail);
    }

}
