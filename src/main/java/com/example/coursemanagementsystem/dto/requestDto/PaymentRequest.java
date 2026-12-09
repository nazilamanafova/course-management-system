package com.example.coursemanagementsystem.dto.requestDto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PaymentRequest {

    @NotNull(message = "enrollmentId is required")
    private Long enrollmentId;

    @DecimalMin(value = "0.0", message = "discount cannot be negative")
    private BigDecimal discount;

    @NotNull(message = "dueDate is required")
    @FutureOrPresent(message = "dueDate cannot be in the past")
    private LocalDate dueDate;
}
