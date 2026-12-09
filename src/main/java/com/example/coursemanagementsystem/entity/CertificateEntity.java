package com.example.coursemanagementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "certificates")
public class CertificateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrollment_id", unique = true)
    private EnrollmentEntity enrollment;

    @Column(nullable = false, unique = true)
    private String serialNumber;

    @Column(nullable = false)
    private String hash;

    private LocalDateTime issuedAt = LocalDateTime.now();
}
