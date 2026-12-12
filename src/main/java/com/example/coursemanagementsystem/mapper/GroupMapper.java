package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.requestDto.GroupCreateRequest;
import com.example.coursemanagementsystem.dto.responseDto.GroupResponse;
import com.example.coursemanagementsystem.entity.CourseEntity;
import com.example.coursemanagementsystem.entity.CourseGroupEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GroupMapper {
    @Mapping(source = "course.id", target = "courseId")
    @Mapping(source = "teacher.id", target = "teacherId")
    GroupResponse toResponse(CourseGroupEntity group);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "enrolledCount", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(source = "request.name", target = "name")
    @Mapping(source = "course", target = "course")
    CourseGroupEntity toEntity(GroupCreateRequest request, CourseEntity course);
}
