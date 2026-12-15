package com.universitynj.lms.dto.student;

import java.util.Set;

public record StudentResponseDto (
        Long id,
        String firstName,
        String lastName,
        Set<Long> groupIds
) {}
