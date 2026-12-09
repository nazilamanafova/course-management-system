package com.example.coursemanagementsystem.controller;

import com.example.coursemanagementsystem.dto.requestDto.StudentEnrollRequest;
import com.example.coursemanagementsystem.dto.responseDto.ApiResponse;
import com.example.coursemanagementsystem.dto.responseDto.EnrollmentResponse;
import com.example.coursemanagementsystem.service.StudentEnrollmentService;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class StudentEnrollmentController {
    private final StudentEnrollmentService studentEnrollmentService;


    @PostMapping("/enroll")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(
            @Valid @RequestBody StudentEnrollRequest request,
            Authentication authentication) {
        EnrollmentResponse response = studentEnrollmentService.enroll(
                authentication.getName(), request.getGroupId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Enrolled successfully.", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getMyEnrollments(Authentication authentication){
        List<EnrollmentResponse> responses = studentEnrollmentService.getMyEnrollments(authentication.getName());

        return ResponseEntity.ok(ApiResponse.success("Enrollments found", responses));
    }
}
