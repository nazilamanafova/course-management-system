package com.example.coursemanagementsystem.dto.requestDto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExamResultRequest {

    @NotNull(message = "Enrollment ID must not be null")
    @Positive(message = "Enrollment ID must be positive")
    private Long enrollmentId;

    @NotNull(message = "Exam score must not be null")
    @DecimalMin(value = "0.0", message = "Exam score must not be less than 0")
    @DecimalMax(value = "60.0", message = "Exam score must not be greater than 60")
    private Double examScore;
}
