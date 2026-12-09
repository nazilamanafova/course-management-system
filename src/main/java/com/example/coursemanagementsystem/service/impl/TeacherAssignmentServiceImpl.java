package com.example.coursemanagementsystem.service.impl;

import com.example.coursemanagementsystem.dto.responseDto.GroupResponse;
import com.example.coursemanagementsystem.entity.CourseGroupEntity;
import com.example.coursemanagementsystem.entity.UserEntity;
import com.example.coursemanagementsystem.enums.GroupStatus;
import com.example.coursemanagementsystem.enums.Role;
import com.example.coursemanagementsystem.exception.BusinessException;
import com.example.coursemanagementsystem.exception.ResourceNotFoundException;
import com.example.coursemanagementsystem.mapper.GroupMapper;
import com.example.coursemanagementsystem.repository.CourseGroupRepository;
import com.example.coursemanagementsystem.repository.UserRepository;
import com.example.coursemanagementsystem.service.TeacherAssignmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherAssignmentServiceImpl implements TeacherAssignmentService {
    private final CourseGroupRepository courseGroupRepository;
    private final UserRepository userRepository;
    private final GroupMapper groupMapper;

    @Override
    @Transactional
    public GroupResponse assignTeacher(Long groupId, Long teacherId) {
        CourseGroupEntity group = courseGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        UserEntity teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));

        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessException("User is not a teacher");
        }
        if (group.getStatus() == GroupStatus.CLOSED) {
            throw new BusinessException("Cannot assign a teacher to a closed group");
        }
        if (group.getTeacher() != null && group.getTeacher().getId().equals(teacherId)) {
            throw new BusinessException("Teacher is already assigned to this group");
        }
        boolean overlaps = courseGroupRepository.findByTeacherId(teacherId).stream()
                .filter(g -> !g.getId().equals(groupId))
                .filter(g -> g.getStatus() != GroupStatus.CLOSED)
                .filter(g -> g.getStartDate() != null && g.getEndDate() != null)
                .anyMatch(g -> !group.getStartDate().isAfter(g.getEndDate())
                        && !group.getEndDate().isBefore(g.getStartDate()));
        if (overlaps) {
            throw new BusinessException("Teacher has another group in the same period");
        }

        group.setTeacher(teacher);
        log.info("Teacher {} assigned to group {}", teacherId, groupId);
        return groupMapper.toResponse(courseGroupRepository.save(group));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupResponse> getMyGroups(String teacherEmail) {
        UserEntity teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        return courseGroupRepository.findByTeacherId(teacher.getId()).stream()
                .map(groupMapper::toResponse)
                .toList();
    }
}
