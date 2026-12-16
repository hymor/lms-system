package com.universitynj.lms.integration;

import com.universitynj.lms.entity.Course;
import com.universitynj.lms.entity.Group;
import com.universitynj.lms.entity.Teacher;
import com.universitynj.lms.entity.Timetable;

import com.universitynj.lms.repository.CourseRepository;
import com.universitynj.lms.repository.GroupRepository;
import com.universitynj.lms.repository.TeacherRepository;
import com.universitynj.lms.repository.TimetableRepository;

import com.universitynj.lms.scheduler.TimetableCleanupScheduler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class TimetableCleanupSchedulerTest extends AbstractIntegrationTest {

    @Autowired
    private TimetableCleanupScheduler scheduler;

    @Autowired
    private TimetableRepository timetableRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    private Group group;
    private Course course;
    private Teacher teacher;

    private OffsetDateTime now;

    @BeforeEach
    void setUp() {
        now = OffsetDateTime.now(ZoneOffset.UTC);

        teacher = new Teacher();
        teacher.setFirstName("John");
        teacher.setLastName("Smith");
        teacher = teacherRepository.save(teacher);

        group = new Group();
        group.setName("Java-101");
        group = groupRepository.save(group);

        course = new Course();
        course.setName("Java Core");
        course.setDescription("Java programming course");
        course.setTeacher(teacher);
        course = courseRepository.save(course);

        jdbcTemplate.update(
                """
                INSERT INTO group_courses (group_id, course_id)
                VALUES (?, ?)
                """,
                group.getId(),
                course.getId()
        );
    }

    // ==================== Fixtures ====================

    private Timetable saveTimetable(OffsetDateTime endDate) {
        Timetable entity = new Timetable();

        entity.setGroup(group);
        entity.setCourse(course);
        entity.setTeacher(teacher);

        entity.setStartDate(endDate.minusHours(2));
        entity.setEndDate(endDate);

        return timetableRepository.save(entity);
    }

    // ==================== Cleanup ====================

    @Test
    void shouldDeleteTimetableOlderThanOneYear() {
        Timetable oldEntry = saveTimetable(
                now.minusYears(1).minusDays(1)
        );

        scheduler.cleanupOldTimetable();

        assertThat(
                timetableRepository.existsById(oldEntry.getId())
        ).isFalse();

        assertThat(timetableRepository.count()).isZero();
    }

    @Test
    void shouldKeepTimetableYoungerThanOneYear() {
        Timetable recentEntry = saveTimetable(
                now.minusYears(1).plusDays(1)
        );

        scheduler.cleanupOldTimetable();

        assertThat(
                timetableRepository.existsById(recentEntry.getId())
        ).isTrue();

        assertThat(timetableRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldKeepFutureTimetable() {
        Timetable futureEntry = saveTimetable(
                now.plusDays(10)
        );

        scheduler.cleanupOldTimetable();

        assertThat(
                timetableRepository.existsById(futureEntry.getId())
        ).isTrue();

        assertThat(timetableRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldDeleteOnlyOldTimetableEntries() {
        Timetable oldEntry1 = saveTimetable(
                now.minusYears(2)
        );

        Timetable oldEntry2 = saveTimetable(
                now.minusYears(1).minusDays(10)
        );

        Timetable recentEntry = saveTimetable(
                now.minusMonths(6)
        );

        Timetable futureEntry = saveTimetable(
                now.plusMonths(1)
        );

        assertThat(timetableRepository.count()).isEqualTo(4);

        scheduler.cleanupOldTimetable();

        assertThat(
                timetableRepository.existsById(oldEntry1.getId())
        ).isFalse();

        assertThat(
                timetableRepository.existsById(oldEntry2.getId())
        ).isFalse();

        assertThat(
                timetableRepository.existsById(recentEntry.getId())
        ).isTrue();

        assertThat(
                timetableRepository.existsById(futureEntry.getId())
        ).isTrue();

        assertThat(timetableRepository.count()).isEqualTo(2);

        // Related entities must remain unchanged

        assertThat(groupRepository.existsById(group.getId()))
                .isTrue();

        assertThat(courseRepository.existsById(course.getId()))
                .isTrue();

        assertThat(teacherRepository.existsById(teacher.getId()))
                .isTrue();

        Long assignmentCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM group_courses
                WHERE group_id = ? AND course_id = ?
                """,
                Long.class,
                group.getId(),
                course.getId()
        );

        assertThat(assignmentCount).isEqualTo(1L);
    }

    @Test
    void shouldHandleEmptyTimetable() {
        assertThat(timetableRepository.count()).isZero();

        scheduler.cleanupOldTimetable();

        assertThat(timetableRepository.count()).isZero();
    }
}