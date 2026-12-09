package com.example.coursemanagementsystem.repository;

import com.example.coursemanagementsystem.entity.ExamResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExamResultRepository extends JpaRepository<ExamResultEntity, Long> {
    Optional<ExamResultEntity> findByEnrollmentId(Long enrollmentId);
    boolean existsByEnrollmentId(Long enrollmentId);
}
