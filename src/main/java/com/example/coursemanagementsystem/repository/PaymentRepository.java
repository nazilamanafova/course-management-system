package com.example.coursemanagementsystem.repository;

import com.example.coursemanagementsystem.entity.PaymentEntity;
import com.example.coursemanagementsystem.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
    boolean existsByEnrollmentId(Long enrollmentId);
    List<PaymentEntity> findByEnrollmentStudentId(Long studentId);
    Optional<PaymentEntity> findByEnrollmentId(Long enrollmentId);
    List<PaymentEntity> findByStatusAndDueDateBefore(PaymentStatus status, LocalDate date);
}
