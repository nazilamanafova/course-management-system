package com.example.coursemanagementsystem.dto.responseDto;

import com.example.coursemanagementsystem.enums.GradeLetter;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CertificateResponse {
    private Long id;
    private Long enrollmentId;
    private String studentName;
    private String courseTitle;
    private String groupName;
    private Double finalScore;
    private GradeLetter grade;
    private String serialNumber;
    private LocalDateTime issuedAt;
}
