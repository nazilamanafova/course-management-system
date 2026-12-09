package com.example.coursemanagementsystem.controller;

import com.example.coursemanagementsystem.dto.requestDto.AbsenceRequest;
import com.example.coursemanagementsystem.dto.responseDto.AbsenceResponse;
import com.example.coursemanagementsystem.dto.responseDto.ApiResponse;
import com.example.coursemanagementsystem.dto.responseDto.AttendanceSummaryResponse;
import com.example.coursemanagementsystem.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    private final AttendanceService attendanceService;

    @PostMapping("/absences")
    public ResponseEntity<ApiResponse<AbsenceResponse>> markAbsence(
            @Valid @RequestBody AbsenceRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Absence recorded",
                        attendanceService.markAbsence(authentication.getName(), request)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<AttendanceSummaryResponse>>> getMyAttendance(
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Attendance found",
                attendanceService.getMyAttendance(authentication.getName())));
    }

    @GetMapping("/groups/{groupId}/absences")
    public ResponseEntity<ApiResponse<List<AbsenceResponse>>> getGroupAbsences(
            @PathVariable Long groupId,
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Absences found",
                attendanceService.getGroupAbsences(authentication.getName(), groupId)));
    }
}
