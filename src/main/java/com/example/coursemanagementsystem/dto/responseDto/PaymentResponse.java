package com.example.coursemanagementsystem.dto.responseDto;

import com.example.coursemanagementsystem.enums.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class PaymentResponse {
    private Long id;
    private Long enrollmentId;
    private BigDecimal originalAmount;
    private BigDecimal discount;
    private BigDecimal finalAmount;
    private LocalDate dueDate;
    private LocalDate paidDate;
    private PaymentStatus status;
}
