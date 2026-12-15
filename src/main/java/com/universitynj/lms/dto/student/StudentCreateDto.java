package com.universitynj.lms.dto.student;

import jakarta.validation.constraints.*;

import java.util.Set;

public record StudentCreateDto (
        @NotBlank(message = "First name is required")
        @Size(max = 100)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100)
        String lastName,

        @NotEmpty(message = "At least one group is required")
        Set<@NotNull @Positive Long> groupIds
) {}
