package com.example.coursemanagementsystem.service;

import com.example.coursemanagementsystem.dto.requestDto.AbsenceRequest;
import com.example.coursemanagementsystem.dto.responseDto.AbsenceResponse;
import com.example.coursemanagementsystem.dto.responseDto.AttendanceSummaryResponse;

import java.util.List;

public interface AttendanceService {
    AbsenceResponse markAbsence(String teacherEmail, AbsenceRequest request);
    List<AttendanceSummaryResponse> getMyAttendance(String studentEmail);
    List<AbsenceResponse> getGroupAbsences(String teacherEmail, Long groupId);
}
