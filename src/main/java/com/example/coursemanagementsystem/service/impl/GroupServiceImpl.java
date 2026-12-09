package com.example.coursemanagementsystem.service.impl;

import com.example.coursemanagementsystem.dto.requestDto.GroupCreateRequest;
import com.example.coursemanagementsystem.dto.responseDto.GroupResponse;
import com.example.coursemanagementsystem.entity.CourseEntity;
import com.example.coursemanagementsystem.entity.CourseGroupEntity;
import com.example.coursemanagementsystem.enums.GroupStatus;
import com.example.coursemanagementsystem.exception.BusinessException;
import com.example.coursemanagementsystem.exception.ResourceNotFoundException;
import com.example.coursemanagementsystem.mapper.GroupMapper;
import com.example.coursemanagementsystem.repository.CourseGroupRepository;
import com.example.coursemanagementsystem.repository.CourseRepository;
import com.example.coursemanagementsystem.service.GroupService;
import com.example.coursemanagementsystem.specification.GroupSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GroupServiceImpl implements GroupService {
    private final CourseGroupRepository courseGroupRepository;
    private final CourseRepository courseRepository;
    private final GroupMapper groupMapper;

    @Override
    @Transactional
    public GroupResponse create(GroupCreateRequest request){
        CourseEntity course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        if (!request.getStartDate().isBefore(request.getEndDate())){
            throw new BusinessException("Start date must be before end date");
        }

        CourseGroupEntity group = new CourseGroupEntity();
        group.setName(request.getName());
        group.setCourse(course);
        group.setCapacity(request.getCapacity());
        group.setTotalSessions(request.getTotalSessions());
        group.setStartDate(request.getStartDate());
        group.setEndDate(request.getEndDate());

        CourseGroupEntity saved = courseGroupRepository.save(group);
        log.info("Group {} created for course {}", saved.getId(), course.getId());
        return groupMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GroupResponse> getAll(String name, GroupStatus status, Long courseId, Long teacherId, Pageable pageable) {
        Specification<CourseGroupEntity> spec = GroupSpecification.filterBy(name, status, courseId, teacherId);
        return courseGroupRepository.findAll(spec, pageable)
                .map(groupMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public GroupResponse getById(Long id) {
        return groupMapper.toResponse(findGroup(id));
    }

    @Override
    @Transactional
    public GroupResponse changeCapacity(Long id, Integer newCapacity) {
        CourseGroupEntity group = findGroup(id);

        if (newCapacity < group.getEnrolledCount()) {
            throw new BusinessException(
                    "Capacity cannot be less than enrolled student count (" + group.getEnrolledCount() + ")");
        }

        group.setCapacity(newCapacity);
        log.info("Group {} capacity changed to {}", id, newCapacity);
        return groupMapper.toResponse(courseGroupRepository.save(group));
    }

    private CourseGroupEntity findGroup(Long id) {
        return courseGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
    }
}
