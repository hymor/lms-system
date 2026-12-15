package com.universitynj.lms.dto.timetable;

import java.time.OffsetDateTime;

public record TimetableUpdateDto  (
        Long groupId,
        Long courseId,
        OffsetDateTime startDate,
        OffsetDateTime endDate
) {}
