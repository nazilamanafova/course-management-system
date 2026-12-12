package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.requestDto.AbsenceRequest;
import com.example.coursemanagementsystem.dto.responseDto.AbsenceResponse;
import com.example.coursemanagementsystem.dto.responseDto.AttendanceSummaryResponse;
import com.example.coursemanagementsystem.entity.AttendanceRecordEntity;
import com.example.coursemanagementsystem.entity.EnrollmentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AttendanceMapper {
    @Mapping(source = "enrollment.id", target = "enrollmentId")
    @Mapping(source = "enrollment.student.id", target = "studentId")
    AbsenceResponse toResponse(AttendanceRecordEntity record);

    List<AbsenceResponse> toResponseList(List<AttendanceRecordEntity> records);

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "enrollment", target = "enrollment")
    @Mapping(source = "request.absenceDate", target = "absenceDate")
    @Mapping(source = "request.reason", target = "reason")
    AttendanceRecordEntity toEntity(AbsenceRequest request, EnrollmentEntity enrollment);

    @Mapping(source = "enrollment.id", target = "enrollmentId")
    @Mapping(source = "enrollment.group.id", target = "groupId")
    @Mapping(source = "enrollment.group.name", target = "groupName")
    @Mapping(source = "enrollment.group.totalSessions", target = "totalSessions")
    @Mapping(source = "absences", target = "absences")
    @Mapping(source = "attendancePercent", target = "attendancePercent")
    @Mapping(source = "belowThreshold", target = "belowThreshold")
    AttendanceSummaryResponse toSummaryResponse(EnrollmentEntity enrollment, long absences,
                                                double attendancePercent, boolean belowThreshold);
}
