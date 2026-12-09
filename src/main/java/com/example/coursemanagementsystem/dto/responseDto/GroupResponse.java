package com.example.coursemanagementsystem.dto.responseDto;

import com.example.coursemanagementsystem.enums.GroupStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class GroupResponse {
    private Long id;
    private String name;
    private Long courseId;
    private Long teacherId;
    private Integer capacity;
    private Integer enrolledCount;
    private Integer totalSessions;
    private GroupStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
}
