package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.responseDto.GroupResponse;
import com.example.coursemanagementsystem.entity.CourseGroupEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GroupMapper {
    @Mapping(source = "course.id", target = "courseId")
    @Mapping(source = "teacher.id", target = "teacherId")
    GroupResponse toResponse(CourseGroupEntity group);
}
