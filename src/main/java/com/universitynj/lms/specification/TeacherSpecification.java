package com.universitynj.lms.specification;

import com.universitynj.lms.entity.Teacher;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class TeacherSpecification {
    private TeacherSpecification() {
    }

    public static Specification<Teacher> hasFirstName(String firstName) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("firstName")),
                        "%" + firstName.toLowerCase(Locale.ROOT) + "%"
                );
    }

    public static Specification<Teacher> hasLastName(String lastName) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("lastName")),
                        "%" + lastName.toLowerCase(Locale.ROOT) + "%"
                );
    }
}
