package com.universitynj.lms.specification;

import com.universitynj.lms.entity.Course;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class CourseSpecification {
    private CourseSpecification() {
    }

    public static Specification<Course> hasName(String name) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + name.toLowerCase(Locale.ROOT) + "%"
                );
    }

    public static Specification<Course> hasDescription(String description) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")),
                        "%" + description.toLowerCase(Locale.ROOT) + "%"
                );
    }
}
