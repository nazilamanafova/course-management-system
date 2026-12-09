package com.example.coursemanagementsystem.service;

import com.example.coursemanagementsystem.dto.responseDto.GroupResponse;

import java.util.List;

public interface TeacherAssignmentService {
    GroupResponse assignTeacher(Long groupId, Long teacherId);
    List<GroupResponse> getMyGroups(String teacherEmail);
}
