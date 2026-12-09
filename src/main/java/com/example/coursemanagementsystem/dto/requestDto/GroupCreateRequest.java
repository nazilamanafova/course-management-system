package com.example.coursemanagementsystem.dto.requestDto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class GroupCreateRequest {
    @NotBlank(message = "name is required")
    private String name;

    @NotNull(message = "courseId is required")
    private Long courseId;

    @NotNull(message = "capacity is required")
    @Min(value = 1, message = "capacity must be at least 1")
    private Integer capacity;

    @NotNull(message = "totalSessions is required")
    @Min(value = 1, message = "totalSessions must be at least 1")
    private Integer totalSessions;

    @NotNull(message = "startDate is required")
    private LocalDate startDate;

    @NotNull(message = "endDate is required")
    private LocalDate endDate;
}
