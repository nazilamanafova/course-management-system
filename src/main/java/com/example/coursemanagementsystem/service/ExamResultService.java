package com.example.coursemanagementsystem.service;

import com.example.coursemanagementsystem.dto.requestDto.ExamResultRequest;
import com.example.coursemanagementsystem.dto.responseDto.ExamResultResponse;

public interface ExamResultService {
    ExamResultResponse saveResult(ExamResultRequest request);
    ExamResultResponse getResult(Long enrollmentId);
}
