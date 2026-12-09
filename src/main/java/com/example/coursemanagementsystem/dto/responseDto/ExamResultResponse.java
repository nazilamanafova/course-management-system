package com.example.coursemanagementsystem.dto.responseDto;

import com.example.coursemanagementsystem.enums.GradeLetter;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExamResultResponse {

    private Long enrollmentId;
    private Double classScore;
    private Double examScore;
    private Double finalScore;
    private GradeLetter grade;
}
