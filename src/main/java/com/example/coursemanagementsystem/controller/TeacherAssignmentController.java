package com.example.coursemanagementsystem.controller;

import com.example.coursemanagementsystem.dto.requestDto.TeacherAssignRequest;
import com.example.coursemanagementsystem.dto.responseDto.ApiResponse;
import com.example.coursemanagementsystem.dto.responseDto.GroupResponse;
import com.example.coursemanagementsystem.service.TeacherAssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher-assignments")
@RequiredArgsConstructor
public class TeacherAssignmentController {

    private final TeacherAssignmentService teacherAssignmentService;

    @PostMapping
    public ResponseEntity<ApiResponse<GroupResponse>> assign(
            @Valid @RequestBody TeacherAssignRequest request) {
        GroupResponse response = teacherAssignmentService.assignTeacher(
                request.getGroupId(), request.getTeacherId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Teacher assigned", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<GroupResponse>>> getMyGroups(
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Groups found",
                teacherAssignmentService.getMyGroups(authentication.getName())));
    }
}
