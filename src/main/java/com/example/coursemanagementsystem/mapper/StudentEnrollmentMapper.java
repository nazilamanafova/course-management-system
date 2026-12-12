package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.responseDto.EnrollmentResponse;
import com.example.coursemanagementsystem.entity.CourseGroupEntity;
import com.example.coursemanagementsystem.entity.EnrollmentEntity;
import com.example.coursemanagementsystem.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StudentEnrollmentMapper {
    @Mapping(source = "student.id", target = "studentId")
    @Mapping(source = "group.id", target = "groupId")
    EnrollmentResponse toResponse(EnrollmentEntity enrollment);

    List<EnrollmentResponse> toResponseList(List<EnrollmentEntity> enrollments);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "classScore", ignore = true)
    @Mapping(target = "enrolledAt", ignore = true)
    @Mapping(source = "student", target = "student")
    @Mapping(source = "group", target = "group")
    EnrollmentEntity toEntity(UserEntity student, CourseGroupEntity group);
}
