package com.example.coursemanagementsystem.specification;

import com.example.coursemanagementsystem.entity.CourseGroupEntity;
import com.example.coursemanagementsystem.enums.GroupStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class GroupSpecification {
    public static Specification<CourseGroupEntity> filterBy(
            String name, GroupStatus status, Long courseId, Long teacherId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (courseId != null) {
                predicates.add(cb.equal(root.get("course").get("id"), courseId));
            }
            if (teacherId != null) {
                predicates.add(cb.equal(root.get("teacher").get("id"), teacherId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
