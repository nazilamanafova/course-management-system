package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.responseDto.AbsenceResponse;
import com.example.coursemanagementsystem.entity.AttendanceRecordEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttendanceMapper {
    @Mapping(source = "enrollment.id", target = "enrollmentId")
    @Mapping(source = "enrollment.student.id", target = "studentId")
    AbsenceResponse toResponse(AttendanceRecordEntity record);
}
