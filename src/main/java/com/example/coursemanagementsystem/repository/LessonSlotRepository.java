package com.example.coursemanagementsystem.repository;

import com.example.coursemanagementsystem.entity.LessonSlotEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LessonSlotRepository extends JpaRepository<LessonSlotEntity, Long> {
    List<LessonSlotEntity> findByGroupId(Long groupId);
}
