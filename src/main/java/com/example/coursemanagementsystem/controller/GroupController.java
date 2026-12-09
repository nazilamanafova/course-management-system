package com.example.coursemanagementsystem.controller;

import com.example.coursemanagementsystem.dto.requestDto.GroupCapacityRequest;
import com.example.coursemanagementsystem.dto.requestDto.GroupCreateRequest;
import com.example.coursemanagementsystem.dto.responseDto.ApiResponse;
import com.example.coursemanagementsystem.dto.responseDto.GroupResponse;
import com.example.coursemanagementsystem.enums.GroupStatus;
import com.example.coursemanagementsystem.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {
    private final GroupService groupService;

    @PostMapping
    public ResponseEntity<ApiResponse<GroupResponse>> create
            (@Valid @RequestBody GroupCreateRequest request){
        GroupResponse response = groupService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Group created", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<GroupResponse>>> getAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) GroupStatus status,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long teacherId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                "Groups retrieved",
                groupService.getAll(name, status, courseId, teacherId, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GroupResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Group found", groupService.getById(id)));
    }

    @PatchMapping("/{id}/capacity")
    public ResponseEntity<ApiResponse<GroupResponse>> changeCapacity(
            @PathVariable Long id,
            @Valid @RequestBody GroupCapacityRequest request) {
        GroupResponse response = groupService.changeCapacity(id, request.getCapacity());
        return ResponseEntity.ok(ApiResponse.success("Capacity updated", response));
    }

}
