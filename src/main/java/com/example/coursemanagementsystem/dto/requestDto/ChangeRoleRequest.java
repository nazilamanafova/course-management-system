package com.example.coursemanagementsystem.dto.requestDto;

import com.example.coursemanagementsystem.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangeRoleRequest {
    @NotNull(message = "role is required")
    private Role role;
}
