package com.universitynj.lms.dto.timetable;

import java.time.OffsetDateTime;

public record TimetableResponseDto  (
        Long id,
        Long groupId,
        Long courseId,
        Long teacherId,
        OffsetDateTime startDate,
        OffsetDateTime endDate
) {}
