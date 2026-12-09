package com.example.coursemanagementsystem.repository;

import com.example.coursemanagementsystem.entity.EnrollmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<EnrollmentEntity, Long> {
    boolean existsByStudentIdAndGroupId(Long studentId, Long groupId);
    List<EnrollmentEntity> findByStudentId(Long studentId);
}
