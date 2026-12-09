package com.example.coursemanagementsystem.service.impl;

import com.example.coursemanagementsystem.dto.responseDto.CertificateResponse;
import com.example.coursemanagementsystem.entity.*;
import com.example.coursemanagementsystem.enums.GradeLetter;
import com.example.coursemanagementsystem.enums.PaymentStatus;
import com.example.coursemanagementsystem.exception.BusinessException;
import com.example.coursemanagementsystem.exception.DuplicateResourceException;
import com.example.coursemanagementsystem.exception.ResourceNotFoundException;
import com.example.coursemanagementsystem.repository.*;
import com.example.coursemanagementsystem.service.CertificateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {
    private static final double MIN_ATTENDANCE_PERCENT = 75.0;

    private final CertificateRepository certificateRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ExamResultRepository examResultRepository;
    private final PaymentRepository paymentRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public CertificateResponse issue(Long enrollmentId) {
        EnrollmentEntity enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        if (certificateRepository.existsByEnrollmentId(enrollmentId)) {
            throw new DuplicateResourceException("Certificate already issued for this enrollment");
        }

        ExamResultEntity exam = checkExamPassed(enrollmentId);
        checkPaymentCompleted(enrollmentId);
        checkAttendance(enrollment);

        String serial = "CERT-" + enrollmentId + "-" + System.currentTimeMillis();

        CertificateEntity certificate = new CertificateEntity();
        certificate.setEnrollment(enrollment);
        certificate.setSerialNumber(serial);
        certificate.setHash(computeHash(serial, enrollment.getStudent().getId(), exam.getFinalScore()));

        CertificateEntity saved = certificateRepository.save(certificate);
        log.info("Certificate {} issued for enrollment {}", serial, enrollmentId);
        return toResponse(saved, exam);
    }

    private ExamResultEntity checkExamPassed(Long enrollmentId) {
        ExamResultEntity exam = examResultRepository.findByEnrollmentId(enrollmentId)
                .orElseThrow(() -> new BusinessException("Exam result not found for this enrollment"));
        if (exam.getGrade() == GradeLetter.F) {
            throw new BusinessException("Student did not pass the exam");
        }
        return exam;
    }

    private void checkPaymentCompleted(Long enrollmentId) {
        PaymentEntity payment = paymentRepository.findByEnrollmentId(enrollmentId)
                .orElseThrow(() -> new BusinessException("Payment not found for this enrollment"));
        if (payment.getStatus() != PaymentStatus.PAID) {
            throw new BusinessException("Payment is not completed");
        }
    }

    private void checkAttendance(EnrollmentEntity enrollment) {
        Integer total = enrollment.getGroup().getTotalSessions();
        if (total == null || total <= 0) {
            return;
        }
        long absences = attendanceRecordRepository.countByEnrollmentId(enrollment.getId());
        double percent = (total - absences) * 100.0 / total;
        if (percent < MIN_ATTENDANCE_PERCENT) {
            throw new BusinessException("Attendance is below 75%");
        }
    }

    private String computeHash(String serial, Long studentId, Double finalScore) {
        try {
            String data = serial + studentId + finalScore;
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data.getBytes());
            return new BigInteger(1, digest).toString(16);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
    @Override
    @Transactional(readOnly = true)
    public List<CertificateResponse> getMyCertificates(String studentEmail) {
        UserEntity student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        return certificateRepository.findByEnrollmentStudentId(student.getId()).stream()
                .map(c -> toResponse(c,
                        examResultRepository.findByEnrollmentId(c.getEnrollment().getId()).orElse(null)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CertificateResponse verify(String serialNumber) {
        CertificateEntity certificate = certificateRepository.findBySerialNumber(serialNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found"));

        ExamResultEntity exam = examResultRepository
                .findByEnrollmentId(certificate.getEnrollment().getId())
                .orElseThrow(() -> new BusinessException("Certificate is not authentic"));

        String expected = computeHash(serialNumber,
                certificate.getEnrollment().getStudent().getId(), exam.getFinalScore());

        if (!expected.equals(certificate.getHash())) {
            throw new BusinessException("Certificate is not authentic");
        }
        return toResponse(certificate, exam);
    }

    private CertificateResponse toResponse(CertificateEntity certificate, ExamResultEntity exam) {
        EnrollmentEntity enrollment = certificate.getEnrollment();

        CertificateResponse response = new CertificateResponse();
        response.setId(certificate.getId());
        response.setEnrollmentId(enrollment.getId());
        response.setStudentName(enrollment.getStudent().getFullName());
        response.setGroupName(enrollment.getGroup().getName());
        response.setCourseTitle(enrollment.getGroup().getCourse().getName());
        response.setSerialNumber(certificate.getSerialNumber());
        response.setIssuedAt(certificate.getIssuedAt());
        if (exam != null) {
            response.setFinalScore(exam.getFinalScore());
            response.setGrade(exam.getGrade());
        }
        return response;
    }
}
