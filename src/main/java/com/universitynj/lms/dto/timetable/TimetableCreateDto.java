package com.universitynj.lms.dto.timetable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record TimetableCreateDto(
    @NotNull(message = "Timetable is required")
    @Positive
    Long groupId,

    @NotNull(message = "Timetable is required")
    @Positive
    Long courseId,

    @NotNull(message = "Start date is required")
    OffsetDateTime startDate,

    @NotNull(message = "End date is required")
    OffsetDateTime endDate
) {}
