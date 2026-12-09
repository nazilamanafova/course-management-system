package com.example.coursemanagementsystem.dto.requestDto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AbsenceRequest {
    @NotNull(message = "enrollmentId is required")
    private Long enrollmentId;

    @NotNull(message = "absenceDate is required")
    @PastOrPresent(message = "absenceDate cannot be in the future")
    private LocalDate absenceDate;

    @Size(max = 255, message = "reason must be at most 255 characters")
    private String reason;

}
