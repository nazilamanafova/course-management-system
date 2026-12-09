package com.example.coursemanagementsystem.repository;

import com.example.coursemanagementsystem.entity.CertificateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<CertificateEntity, Long> {
    boolean existsByEnrollmentId(Long enrollmentId);
    Optional<CertificateEntity> findBySerialNumber(String serialNumber);
    List<CertificateEntity> findByEnrollmentStudentId(Long studentId);
}
