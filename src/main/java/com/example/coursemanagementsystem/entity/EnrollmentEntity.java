package com.example.coursemanagementsystem.entity;

import com.example.coursemanagementsystem.enums.EnrollmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "enrollments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "group_id"}))
public class EnrollmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id")
    private UserEntity student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id")
    private CourseGroupEntity group;

    @Enumerated(EnumType.STRING)
    private EnrollmentStatus status = EnrollmentStatus.ACTIVE;

    @DecimalMin(value = "0.0", message = "Class score cannot be less than 0")
    @DecimalMax(value = "40.0", message = "Class score cannot be greater than 40")
    private Double classScore;

    private LocalDateTime enrolledAt = LocalDateTime.now();
}
