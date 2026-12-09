package com.example.coursemanagementsystem.repository;

import com.example.coursemanagementsystem.entity.AttendanceRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecordEntity, Long> {
    boolean existsByEnrollmentIdAndAbsenceDate(Long enrollmentId, LocalDate date);
    long countByEnrollmentId(Long enrollmentId);
    List<AttendanceRecordEntity> findByEnrollmentGroupId(Long groupId);
}
