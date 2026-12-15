package com.universitynj.lms.specification;

import com.universitynj.lms.entity.Student;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class StudentSpecification {
    private StudentSpecification() {
    }

    public static Specification<Student> hasFirstName(String firstName) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("firstName")),
                        "%" + firstName.toLowerCase(Locale.ROOT) + "%"
                );
    }

    public static Specification<Student> hasLastName(String lastName) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("lastName")),
                        "%" + lastName.toLowerCase(Locale.ROOT) + "%"
                );
    }
}
