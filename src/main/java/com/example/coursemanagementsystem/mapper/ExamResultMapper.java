package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.responseDto.ExamResultResponse;
import com.example.coursemanagementsystem.entity.EnrollmentEntity;
import com.example.coursemanagementsystem.entity.ExamResultEntity;
import com.example.coursemanagementsystem.enums.GradeLetter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ExamResultMapper {

    @Mapping(source = "enrollment.id", target = "enrollmentId")
    @Mapping(source = "enrollment.classScore", target = "classScore")
    ExamResultResponse toResponse(ExamResultEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "enrollment", target = "enrollment")
    @Mapping(source = "examScore", target = "examScore")
    @Mapping(source = "finalScore", target = "finalScore")
    @Mapping(source = "grade", target = "grade")
    ExamResultEntity toEntity(EnrollmentEntity enrollment, double examScore,
                              double finalScore, GradeLetter grade);
}
