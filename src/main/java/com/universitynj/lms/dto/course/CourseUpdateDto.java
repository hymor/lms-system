package com.universitynj.lms.dto.course;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CourseUpdateDto(

        @NotBlank(message = "Course name is required")
        @Size(max = 100, message = "Course name is too long")
        String name,

        @NotBlank(message = "Course description is required")
        @Size(max = 250, message = "Course description is too long")
        String description,

        @NotNull(message = "Teacher is required")
        @Positive
        Long teacherId

) {}
