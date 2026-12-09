package com.example.coursemanagementsystem.dto.responseDto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AttendanceSummaryResponse {
    private Long enrollmentId;
    private Long groupId;
    private String groupName;
    private Integer totalSessions;
    private long absences;
    private double attendancePercent;
    private boolean belowThreshold;
}
