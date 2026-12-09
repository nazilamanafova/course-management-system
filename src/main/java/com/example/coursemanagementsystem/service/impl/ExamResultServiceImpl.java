package com.example.coursemanagementsystem.service.impl;

import com.example.coursemanagementsystem.dto.requestDto.ExamResultRequest;
import com.example.coursemanagementsystem.dto.responseDto.ExamResultResponse;
import com.example.coursemanagementsystem.entity.EnrollmentEntity;
import com.example.coursemanagementsystem.entity.ExamResultEntity;
import com.example.coursemanagementsystem.enums.EnrollmentStatus;
import com.example.coursemanagementsystem.enums.GradeLetter;
import com.example.coursemanagementsystem.exception.BusinessException;
import com.example.coursemanagementsystem.exception.DuplicateResourceException;
import com.example.coursemanagementsystem.exception.ResourceNotFoundException;
import com.example.coursemanagementsystem.mapper.ExamResultMapper;
import com.example.coursemanagementsystem.repository.EnrollmentRepository;
import com.example.coursemanagementsystem.repository.ExamResultRepository;
import com.example.coursemanagementsystem.service.ExamResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamResultServiceImpl implements ExamResultService {

    private static final double MIN_ENTRY_SCORE = 17;
    private static final double MIN_EXAM_SCORE = 24.0;

    private final EnrollmentRepository enrollmentRepository;
    private final ExamResultRepository examResultRepository;
    private final ExamResultMapper examResultMapper;


    @Override
    @Transactional
    public ExamResultResponse saveResult(ExamResultRequest request) {

        EnrollmentEntity enrollment = enrollmentRepository.findById(request.getEnrollmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        validateEnrollment(enrollment);

        if (examResultRepository.existsByEnrollmentId(enrollment.getId())) {
            throw new DuplicateResourceException(
                    "Exam result has already been recorded for this enrollment");
        }

        double examScore = request.getExamScore();
        double classScore = enrollment.getClassScore();

        double finalScore = calculateFinalScore(classScore, examScore);
        GradeLetter grade = determineGrade(finalScore, examScore);

        ExamResultEntity result = new ExamResultEntity();
        result.setEnrollment(enrollment);
        result.setExamScore(examScore);
        result.setFinalScore(finalScore);
        result.setGrade(grade);

        ExamResultEntity savedResult = examResultRepository.save(result);

        log.info("Exam result saved: enrollmentId={}, finalScore={}, grade={}",
                enrollment.getId(), finalScore, grade);

        return examResultMapper.toResponse(savedResult);
    }

    @Override
    @Transactional(readOnly = true)
    public ExamResultResponse getResult(Long enrollmentId) {
        ExamResultEntity result = examResultRepository.findByEnrollmentId(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam result not found"));

        return examResultMapper.toResponse(result);
    }

    private void validateEnrollment(EnrollmentEntity enrollment) {

        if (enrollment.getStatus() == EnrollmentStatus.FAILED_ABSENCE) {
            throw new BusinessException(
                    "Student failed due to absence, exam score cannot be recorded");
        }

        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessException(
                    "Exam score can only be recorded for an active enrollment");
        }

        if (enrollment.getClassScore() == null
                || enrollment.getClassScore() < MIN_ENTRY_SCORE) {
            throw new BusinessException(
                    "Student's course score is insufficient to take the final exam");
        }
    }

    private double calculateFinalScore(double classScore, double examScore) {
        return classScore + examScore;
    }

    private GradeLetter determineGrade(double finalScore, double examScore) {

        if (examScore < MIN_EXAM_SCORE) {
            return GradeLetter.F;
        }

        return GradeLetter.fromScore(finalScore);
    }
}
