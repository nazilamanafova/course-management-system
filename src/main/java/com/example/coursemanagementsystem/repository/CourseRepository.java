package com.example.coursemanagementsystem.repository;

import com.example.coursemanagementsystem.entity.CourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<CourseEntity, Long> {
}
