package com.example.coursemanagementsystem.entity;

import com.example.coursemanagementsystem.enums.GradeLetter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "exam_results")
public class ExamResultEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrollment_id", unique = true)
    private EnrollmentEntity enrollment;

    private Double examScore;

    private Double finalScore;

    @Enumerated(EnumType.STRING)
    private GradeLetter grade;

    private LocalDateTime createdAt = LocalDateTime.now();
}
