package com.example.coursemanagementsystem.service;

import com.example.coursemanagementsystem.dto.requestDto.GroupCreateRequest;
import com.example.coursemanagementsystem.dto.responseDto.GroupResponse;
import com.example.coursemanagementsystem.enums.GroupStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface GroupService {
    GroupResponse create(GroupCreateRequest request);
    GroupResponse getById(Long id);
    Page<GroupResponse> getAll(String name, GroupStatus status, Long courseId, Long teacherId, Pageable pageable);
    GroupResponse changeCapacity(Long id, Integer newCapacity);
}
