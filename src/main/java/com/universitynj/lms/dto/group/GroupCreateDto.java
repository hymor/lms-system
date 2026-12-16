package com.universitynj.lms.dto.group;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GroupCreateDto (
        @NotBlank(message = "Group name is required")
        @Size(max = 100, message = "Group name is too long")
        String name
) {}
