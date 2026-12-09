package com.example.coursemanagementsystem.entity;

import com.example.coursemanagementsystem.enums.GroupStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "course_groups")
public class CourseGroupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id")
    private CourseEntity course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private UserEntity teacher;

    @Column(nullable = false)
    private Integer capacity;

    private Integer enrolledCount = 0;

    private Integer totalSessions;

    @Enumerated(EnumType.STRING)
    private GroupStatus status = GroupStatus.OPEN;

    private LocalDate startDate;
    private LocalDate endDate;

    @Version
    private Long version;             // son yer üçün eyni anda yazılmanın qarşısı

}
