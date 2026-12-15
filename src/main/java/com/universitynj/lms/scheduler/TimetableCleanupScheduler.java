package com.universitynj.lms.scheduler;

import com.universitynj.lms.repository.TimetableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimetableCleanupScheduler {

    private final TimetableRepository timetableRepository;

    @Scheduled(cron = "0 0 3 * * *", zone = "UTC")
    //@Scheduled(cron = "*/10 * * * * *")
    @Transactional
    public void cleanupOldTimetable() {
        OffsetDateTime threshold =
                OffsetDateTime.now(ZoneOffset.UTC).minusYears(1);

        long deleted = timetableRepository
                .deleteByEndDateBefore(threshold);

        log.info("Timetable cleanup: {} entries deleted", deleted);
    }
}