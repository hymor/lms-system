package com.universitynj.lms.dto.course;

public record CourseResponseDto(
        Long id,
        String name,
        String description,
        Long teacherId
) {}
