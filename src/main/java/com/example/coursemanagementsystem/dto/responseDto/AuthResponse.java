package com.example.coursemanagementsystem.dto.responseDto;

import com.example.coursemanagementsystem.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tokenType;
    private String email;
    private Role role;
}
