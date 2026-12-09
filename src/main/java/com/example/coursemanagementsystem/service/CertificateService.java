package com.example.coursemanagementsystem.service;

import com.example.coursemanagementsystem.dto.responseDto.CertificateResponse;

import java.util.List;

public interface CertificateService {
    CertificateResponse issue(Long enrollmentId);
    List<CertificateResponse> getMyCertificates(String studentEmail);
    CertificateResponse verify(String serialNumber);
}
