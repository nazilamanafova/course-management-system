package com.example.coursemanagementsystem.repository;

import com.example.coursemanagementsystem.entity.CourseGroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CourseGroupRepository extends JpaRepository<CourseGroupEntity, Long>,
        JpaSpecificationExecutor<CourseGroupEntity> {
    List<CourseGroupEntity> findByTeacherId(Long teacherId);
}
