package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.responseDto.ExamResultResponse;
import com.example.coursemanagementsystem.entity.ExamResultEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ExamResultMapper {

    @Mapping(source = "enrollment.id", target = "enrollmentId")
    @Mapping(source = "enrollment.classScore", target = "classScore")
    ExamResultResponse toResponse(ExamResultEntity entity);
}
