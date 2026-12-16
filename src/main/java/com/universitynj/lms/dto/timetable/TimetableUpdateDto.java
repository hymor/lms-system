package com.universitynj.lms.dto.timetable;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.OffsetDateTime;

public record TimetableUpdateDto(

        @NotNull(message = "Group is required")
        @Positive
        Long groupId,

        @NotNull(message = "Course is required")
        @Positive
        Long courseId,

        @NotNull(message = "Start date is required")
        OffsetDateTime startDate,

        @NotNull(message = "End date is required")
        OffsetDateTime endDate

) {}