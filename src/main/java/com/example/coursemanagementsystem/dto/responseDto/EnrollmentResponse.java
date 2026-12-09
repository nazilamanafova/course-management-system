package com.example.coursemanagementsystem.dto.responseDto;

import com.example.coursemanagementsystem.enums.EnrollmentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class EnrollmentResponse {
    private Long id;
    private Long studentId;
    private Long groupId;
    private EnrollmentStatus status;
    private Double classScore;
    private LocalDateTime enrolledAt;
}
