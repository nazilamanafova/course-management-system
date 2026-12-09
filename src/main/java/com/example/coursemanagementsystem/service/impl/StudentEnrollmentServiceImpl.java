package com.example.coursemanagementsystem.service.impl;

import com.example.coursemanagementsystem.dto.responseDto.EnrollmentResponse;
import com.example.coursemanagementsystem.entity.CourseGroupEntity;
import com.example.coursemanagementsystem.entity.EnrollmentEntity;
import com.example.coursemanagementsystem.entity.UserEntity;
import com.example.coursemanagementsystem.enums.AccessStatus;
import com.example.coursemanagementsystem.enums.GroupStatus;
import com.example.coursemanagementsystem.exception.AccessFrozenException;
import com.example.coursemanagementsystem.exception.BusinessException;
import com.example.coursemanagementsystem.exception.ResourceNotFoundException;
import com.example.coursemanagementsystem.mapper.StudentEnrollmentMapper;
import com.example.coursemanagementsystem.repository.CourseGroupRepository;
import com.example.coursemanagementsystem.repository.EnrollmentRepository;
import com.example.coursemanagementsystem.repository.UserRepository;
import com.example.coursemanagementsystem.service.StudentEnrollmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class StudentEnrollmentServiceImpl implements StudentEnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseGroupRepository courseGroupRepository;
    private final UserRepository userRepository;
    private final StudentEnrollmentMapper studentEnrollmentMapper;

    @Override
    @Transactional
    public EnrollmentResponse enroll(String studentEmail, Long groupId){
        UserEntity student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getAccessStatus() == AccessStatus.FROZEN) {
            throw new AccessFrozenException("Your account is frozen");
        }

        CourseGroupEntity group = courseGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        if (group.getStatus() != GroupStatus.OPEN) {
            throw new BusinessException("Group is not open for enrollment");
        }

        if (enrollmentRepository.existsByStudentIdAndGroupId(student.getId(), groupId)) {
            throw new BusinessException("Already enrolled in this group");
        }

        if (group.getEnrolledCount() >= group.getCapacity()) {
            throw new BusinessException("Group is full");
        }

        EnrollmentEntity enrollment = new EnrollmentEntity();
        enrollment.setStudent(student);
        enrollment.setGroup(group);
        EnrollmentEntity saved = enrollmentRepository.save(enrollment);

        group.setEnrolledCount(group.getEnrolledCount() + 1);
        if (group.getEnrolledCount() >= group.getCapacity()) {
            group.setStatus(GroupStatus.FULL);
        }
        courseGroupRepository.save(group);

        log.info("Student {} enrolled in group {}", student.getId(), groupId);
        return studentEnrollmentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getMyEnrollments(String studentEmail) {
        UserEntity student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return enrollmentRepository.findByStudentId(student.getId()).stream()
                .map(studentEnrollmentMapper::toResponse)
                .toList();
    }
}
