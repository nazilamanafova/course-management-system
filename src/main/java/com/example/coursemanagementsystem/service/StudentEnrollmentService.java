package com.example.coursemanagementsystem.service;

import com.example.coursemanagementsystem.dto.responseDto.EnrollmentResponse;

import java.util.List;

public interface StudentEnrollmentService {
    EnrollmentResponse enroll(String studentEmail, Long groupId);
    List<EnrollmentResponse> getMyEnrollments(String studentEmail);
}
