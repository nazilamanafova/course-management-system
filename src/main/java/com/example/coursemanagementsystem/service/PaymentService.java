package com.example.coursemanagementsystem.service;

import com.example.coursemanagementsystem.dto.requestDto.PaymentRequest;
import com.example.coursemanagementsystem.dto.responseDto.PaymentResponse;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {
    PaymentResponse create(PaymentRequest request);
    PaymentResponse pay(Long paymentId, String studentEmail);
    List<PaymentResponse> getMyPayments(String studentEmail);
    BigDecimal topUpBalance(Long studentId, BigDecimal amount);
}
