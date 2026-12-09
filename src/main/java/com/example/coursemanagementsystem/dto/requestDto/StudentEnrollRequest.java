package com.example.coursemanagementsystem.dto.requestDto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentEnrollRequest {
    @NotNull(message = "groupId is required")
    private Long groupId;
}
