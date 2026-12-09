package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.responseDto.EnrollmentResponse;
import com.example.coursemanagementsystem.entity.EnrollmentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StudentEnrollmentMapper {
    @Mapping(source = "student.id", target = "studentId")
    @Mapping(source = "group.id", target = "groupId")
    EnrollmentResponse toResponse(EnrollmentEntity enrollment);
}
