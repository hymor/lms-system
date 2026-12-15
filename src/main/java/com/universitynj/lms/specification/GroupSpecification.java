package com.universitynj.lms.specification;

import com.universitynj.lms.entity.Group;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class GroupSpecification {
    private GroupSpecification() {
    }

    public static Specification<Group> hasName(String name) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + name.toLowerCase(Locale.ROOT) + "%"
                );
    }


}
