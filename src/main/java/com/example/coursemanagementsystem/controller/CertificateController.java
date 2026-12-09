package com.example.coursemanagementsystem.controller;

import com.example.coursemanagementsystem.dto.requestDto.CertificateRequest;
import com.example.coursemanagementsystem.dto.responseDto.ApiResponse;
import com.example.coursemanagementsystem.dto.responseDto.CertificateResponse;
import com.example.coursemanagementsystem.service.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
public class CertificateController {
    private final CertificateService certificateService;

    @PostMapping
    public ResponseEntity<ApiResponse<CertificateResponse>> issue(
            @Valid @RequestBody CertificateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Certificate issued",
                        certificateService.issue(request.getEnrollmentId())));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<CertificateResponse>>> getMyCertificates(
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Certificates found",
                certificateService.getMyCertificates(authentication.getName())));
    }

    @GetMapping("/verify/{serialNumber}")
    public ResponseEntity<ApiResponse<CertificateResponse>> verify(@PathVariable String serialNumber) {
        return ResponseEntity.ok(ApiResponse.success("Certificate is authentic",
                certificateService.verify(serialNumber)));
    }
}
