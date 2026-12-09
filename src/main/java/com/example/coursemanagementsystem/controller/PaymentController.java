package com.example.coursemanagementsystem.controller;

import com.example.coursemanagementsystem.dto.requestDto.BalanceTopUpRequest;
import com.example.coursemanagementsystem.dto.requestDto.PaymentRequest;
import com.example.coursemanagementsystem.dto.responseDto.ApiResponse;
import com.example.coursemanagementsystem.dto.responseDto.PaymentResponse;
import com.example.coursemanagementsystem.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> create(
            @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment created", paymentService.create(request)));
    }
    @PostMapping("/{id}/pay")
    public ResponseEntity<ApiResponse<PaymentResponse>> pay(
            @PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Payment completed",
                paymentService.pay(id, authentication.getName())));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getMyPayments(
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Payments found",
                paymentService.getMyPayments(authentication.getName())));
    }
    @PostMapping("/top-up")
    public ResponseEntity<ApiResponse<BigDecimal>> topUp(
            @Valid @RequestBody BalanceTopUpRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Balance updated",
                paymentService.topUpBalance(request.getStudentId(), request.getAmount())));
    }
}
