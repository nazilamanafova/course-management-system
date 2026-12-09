package com.example.coursemanagementsystem.controller;

import com.example.coursemanagementsystem.dto.requestDto.ExamResultRequest;
import com.example.coursemanagementsystem.dto.responseDto.ApiResponse;
import com.example.coursemanagementsystem.dto.responseDto.ExamResultResponse;
import com.example.coursemanagementsystem.service.ExamResultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamResultService examService;

    @PostMapping
    public ResponseEntity<ApiResponse<ExamResultResponse>> save(@Valid @RequestBody ExamResultRequest request) {

        ExamResultResponse response = examService.saveResult(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Exam result saved", response));
    }


    @GetMapping("/results/{enrollmentId}")
    public ResponseEntity<ApiResponse<ExamResultResponse>> getResultByEnrollmentId(
            @PathVariable Long enrollmentId) {

        ExamResultResponse response = examService.getResult(enrollmentId);

        return ResponseEntity.ok(
                ApiResponse.success("Exam result found", response));
    }
}
