package com.universitynj.lms.repository;

import com.universitynj.lms.entity.Timetable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.OffsetDateTime;

public interface TimetableRepository extends
        JpaRepository<Timetable, Long>,
        JpaSpecificationExecutor<Timetable> {

    long deleteByEndDateBefore(OffsetDateTime date);
}
