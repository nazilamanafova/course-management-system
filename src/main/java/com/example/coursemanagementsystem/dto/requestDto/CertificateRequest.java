package com.example.coursemanagementsystem.dto.requestDto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CertificateRequest {
    @NotNull(message = "enrollmentId is required")
    private Long enrollmentId;
}
