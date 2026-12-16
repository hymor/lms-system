package com.universitynj.lms.dto.student;

import jakarta.validation.constraints.*;

import java.util.Set;

public record StudentUpdateDto (
        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name is too long")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name is too long")
        String lastName,

        @NotEmpty(message = "At least one group is required")
        Set<@NotNull @Positive Long> groupIds
) {}
