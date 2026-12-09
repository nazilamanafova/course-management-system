package com.example.coursemanagementsystem.dto.responseDto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AbsenceResponse {
    private Long id;
    private Long enrollmentId;
    private Long studentId;
    private LocalDate absenceDate;
    private String reason;
}
