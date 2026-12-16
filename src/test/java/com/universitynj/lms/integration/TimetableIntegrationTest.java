package com.universitynj.lms.integration;

import com.universitynj.lms.dto.timetable.TimetableCreateDto;
import com.universitynj.lms.dto.timetable.TimetableResponseDto;
import com.universitynj.lms.dto.timetable.TimetableUpdateDto;

import com.universitynj.lms.entity.Course;
import com.universitynj.lms.entity.Group;
import com.universitynj.lms.entity.Teacher;
import com.universitynj.lms.entity.Timetable;

import com.universitynj.lms.repository.CourseRepository;
import com.universitynj.lms.repository.GroupRepository;
import com.universitynj.lms.repository.TeacherRepository;
import com.universitynj.lms.repository.TimetableRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import tools.jackson.databind.JsonNode;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TimetableIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TimetableRepository timetableRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    private Group group;
    private Group anotherGroup;

    private Teacher teacher;
    private Teacher anotherTeacher;

    private Course course;
    private Course anotherCourse;

    private Timetable timetable;

    private OffsetDateTime startDate;
    private OffsetDateTime endDate;

    @BeforeEach
    void setUp() {
        startDate = OffsetDateTime.parse(
                "2030-01-15T10:00:00Z"
        );

        endDate = startDate.plusHours(2);

        teacher = saveTeacher("John", "Smith");
        anotherTeacher = saveTeacher("Albert", "Einstein");

        group = saveGroup("Java-101");
        anotherGroup = saveGroup("Spring-101");

        course = saveCourse(
                "Java Core",
                teacher
        );

        anotherCourse = saveCourse(
                "Spring Boot",
                anotherTeacher
        );

        assignCourse(group, course);
        assignCourse(anotherGroup, anotherCourse);

        timetable = saveTimetable(
                group,
                course,
                teacher,
                startDate,
                endDate
        );
    }

    // ==================== Fixtures ====================

    private Teacher saveTeacher(
            String firstName,
            String lastName
    ) {
        Teacher entity = new Teacher();

        entity.setFirstName(firstName);
        entity.setLastName(lastName);

        return teacherRepository.save(entity);
    }

    private Group saveGroup(String name) {
        Group entity = new Group();
        entity.setName(name);

        return groupRepository.save(entity);
    }

    private Course saveCourse(
            String name,
            Teacher teacher
    ) {
        Course entity = new Course();

        entity.setName(name);
        entity.setDescription(name + " programming course");
        entity.setTeacher(teacher);

        return courseRepository.save(entity);
    }

    private void assignCourse(Group group, Course course) {
        jdbcTemplate.update(
                """
                INSERT INTO group_courses (group_id, course_id)
                VALUES (?, ?)
                """,
                group.getId(),
                course.getId()
        );
    }

    private Timetable saveTimetable(
            Group group,
            Course course,
            Teacher teacher,
            OffsetDateTime start,
            OffsetDateTime end
    ) {
        Timetable entity = new Timetable();

        entity.setGroup(group);
        entity.setCourse(course);
        entity.setTeacher(teacher);
        entity.setStartDate(start);
        entity.setEndDate(end);

        return timetableRepository.save(entity);
    }

    private void saveAnotherTimetable() {
        saveTimetable(
                anotherGroup,
                anotherCourse,
                anotherTeacher,
                startDate.plusDays(1),
                endDate.plusDays(1)
        );
    }

    private Long findTimetableTeacherId(Long id) {
        return jdbcTemplate.queryForObject(
                """
                SELECT teacher_id
                FROM timetable
                WHERE id = ?
                """,
                Long.class,
                id
        );
    }

    private Long findTimetableGroupId(Long id) {
        return jdbcTemplate.queryForObject(
                """
                SELECT group_id
                FROM timetable
                WHERE id = ?
                """,
                Long.class,
                id
        );
    }

    private Long findTimetableCourseId(Long id) {
        return jdbcTemplate.queryForObject(
                """
                SELECT course_id
                FROM timetable
                WHERE id = ?
                """,
                Long.class,
                id
        );
    }

    private void assertTimetableUnchanged() {
        Timetable unchanged = timetableRepository
                .findById(timetable.getId())
                .orElseThrow();

        assertThat(unchanged.getStartDate().toInstant())
                .isEqualTo(startDate.toInstant());

        assertThat(unchanged.getEndDate().toInstant())
                .isEqualTo(endDate.toInstant());

        assertThat(findTimetableGroupId(timetable.getId()))
                .isEqualTo(group.getId());

        assertThat(findTimetableCourseId(timetable.getId()))
                .isEqualTo(course.getId());

        assertThat(findTimetableTeacherId(timetable.getId()))
                .isEqualTo(teacher.getId());
    }

    private JsonNode getTimetablePage(String query) {
        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/timetable" + query,
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        return body;
    }

    private void assertSingleEntry(JsonNode body, Long id) {
        JsonNode content = body.get("content");

        assertThat(content.size()).isEqualTo(1);

        assertThat(content.get(0).get("id").asLong())
                .isEqualTo(id);
    }

    // ==================== Create ====================

    @Test
    void shouldCreateTimetable() {
        OffsetDateTime start = startDate.plusDays(2);
        OffsetDateTime end = endDate.plusDays(2);

        TimetableCreateDto dto = new TimetableCreateDto(
                group.getId(),
                course.getId(),
                start,
                end
        );

        ResponseEntity<TimetableResponseDto> response =
                restTemplate.postForEntity(
                        baseUrl + "/timetable",
                        dto,
                        TimetableResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        TimetableResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isNotNull();

        assertThat(body.groupId()).isEqualTo(group.getId());
        assertThat(body.courseId()).isEqualTo(course.getId());
        assertThat(body.teacherId()).isEqualTo(teacher.getId());

        assertThat(body.startDate().toInstant())
                .isEqualTo(start.toInstant());

        assertThat(body.endDate().toInstant())
                .isEqualTo(end.toInstant());

        Timetable saved = timetableRepository
                .findById(body.id())
                .orElseThrow();

        assertThat(saved.getStartDate().toInstant())
                .isEqualTo(start.toInstant());

        assertThat(saved.getEndDate().toInstant())
                .isEqualTo(end.toInstant());

        assertThat(findTimetableTeacherId(body.id()))
                .isEqualTo(teacher.getId());

        assertThat(findTimetableGroupId(body.id()))
                .isEqualTo(group.getId());

        assertThat(findTimetableCourseId(body.id()))
                .isEqualTo(course.getId());
    }

    // ==================== Read ====================

    @Test
    void shouldGetTimetableById() {
        ResponseEntity<TimetableResponseDto> response =
                restTemplate.getForEntity(
                        baseUrl + "/timetable/" + timetable.getId(),
                        TimetableResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        TimetableResponseDto body = response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.id()).isEqualTo(timetable.getId());
        assertThat(body.groupId()).isEqualTo(group.getId());
        assertThat(body.courseId()).isEqualTo(course.getId());
        assertThat(body.teacherId()).isEqualTo(teacher.getId());

        assertThat(body.startDate().toInstant())
                .isEqualTo(startDate.toInstant());

        assertThat(body.endDate().toInstant())
                .isEqualTo(endDate.toInstant());
    }

    @Test
    void shouldGetAllTimetables() {
        saveAnotherTimetable();

        JsonNode body = getTimetablePage("");

        assertThat(body.get("content").size()).isEqualTo(2);
        assertThat(body.get("totalElements").asLong())
                .isEqualTo(2);
    }

    // ==================== Update ====================

    @Test
    void shouldUpdateTimetable() {
        OffsetDateTime newStart = startDate.plusDays(3);
        OffsetDateTime newEnd = endDate.plusDays(3);

        TimetableUpdateDto dto = new TimetableUpdateDto(
                anotherGroup.getId(),
                anotherCourse.getId(),
                newStart,
                newEnd
        );

        ResponseEntity<TimetableResponseDto> response =
                restTemplate.exchange(
                        baseUrl + "/timetable/" + timetable.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        TimetableResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        TimetableResponseDto body = response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.id()).isEqualTo(timetable.getId());

        assertThat(body.groupId())
                .isEqualTo(anotherGroup.getId());

        assertThat(body.courseId())
                .isEqualTo(anotherCourse.getId());

        assertThat(body.teacherId())
                .isEqualTo(anotherTeacher.getId());

        assertThat(body.startDate().toInstant())
                .isEqualTo(newStart.toInstant());

        assertThat(body.endDate().toInstant())
                .isEqualTo(newEnd.toInstant());

        Timetable updated = timetableRepository
                .findById(timetable.getId())
                .orElseThrow();

        assertThat(updated.getStartDate().toInstant())
                .isEqualTo(newStart.toInstant());

        assertThat(updated.getEndDate().toInstant())
                .isEqualTo(newEnd.toInstant());

        assertThat(findTimetableGroupId(timetable.getId()))
                .isEqualTo(anotherGroup.getId());

        assertThat(findTimetableCourseId(timetable.getId()))
                .isEqualTo(anotherCourse.getId());

        assertThat(findTimetableTeacherId(timetable.getId()))
                .isEqualTo(anotherTeacher.getId());
    }

    // ==================== Delete ====================

    @Test
    void shouldDeleteTimetable() {
        ResponseEntity<Void> response =
                restTemplate.exchange(
                        baseUrl + "/timetable/" + timetable.getId(),
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        Void.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(timetableRepository.existsById(timetable.getId()))
                .isFalse();

        assertThat(groupRepository.existsById(group.getId()))
                .isTrue();

        assertThat(courseRepository.existsById(course.getId()))
                .isTrue();

        assertThat(teacherRepository.existsById(teacher.getId()))
                .isTrue();
    }

    // ==================== Not found ====================

    @Test
    void shouldReturn404WhenTimetableNotFound() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        baseUrl + "/timetable/" + Long.MAX_VALUE,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldRejectCreationWithUnknownGroup() {
        TimetableCreateDto dto = new TimetableCreateDto(
                Long.MAX_VALUE,
                course.getId(),
                startDate,
                endDate
        );

        long countBefore = timetableRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/timetable",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(timetableRepository.count())
                .isEqualTo(countBefore);
    }

    @Test
    void shouldRejectCreationWithUnknownCourse() {
        TimetableCreateDto dto = new TimetableCreateDto(
                group.getId(),
                Long.MAX_VALUE,
                startDate,
                endDate
        );

        long countBefore = timetableRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/timetable",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(timetableRepository.count())
                .isEqualTo(countBefore);
    }

    // ==================== Business rules ====================

    @Test
    void shouldRejectCourseNotAssignedToGroup() {
        TimetableCreateDto dto = new TimetableCreateDto(
                group.getId(),
                anotherCourse.getId(),
                startDate,
                endDate
        );

        long countBefore = timetableRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/timetable",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        assertThat(timetableRepository.count())
                .isEqualTo(countBefore);
    }

    // ==================== Validation ====================

    @Test
    void shouldRejectEndDateBeforeStartDate() {
        TimetableCreateDto dto = new TimetableCreateDto(
                group.getId(),
                course.getId(),
                endDate,
                startDate
        );

        long countBefore = timetableRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/timetable",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(timetableRepository.count())
                .isEqualTo(countBefore);
    }

    @Test
    void shouldRejectEqualStartAndEndDates() {
        TimetableCreateDto dto = new TimetableCreateDto(
                group.getId(),
                course.getId(),
                startDate,
                startDate
        );

        long countBefore = timetableRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/timetable",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(timetableRepository.count())
                .isEqualTo(countBefore);
    }

    @Test
    void shouldRejectUpdateWithInvalidDates() {
        TimetableUpdateDto dto = new TimetableUpdateDto(
                anotherGroup.getId(),
                anotherCourse.getId(),
                endDate,
                startDate
        );

        ResponseEntity<String> response =
                restTemplate.exchange(
                        baseUrl + "/timetable/" + timetable.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertTimetableUnchanged();
    }

    @Test
    void shouldRejectUpdateWithMissingEndDate() {
        TimetableUpdateDto dto = new TimetableUpdateDto(
                group.getId(),
                course.getId(),
                startDate,
                null
        );

        ResponseEntity<String> response =
                restTemplate.exchange(
                        baseUrl + "/timetable/" + timetable.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertTimetableUnchanged();
    }

    // ==================== Filtering ====================

    @Test
    void shouldFilterTimetableByGroup() {
        saveAnotherTimetable();

        JsonNode body = getTimetablePage(
                "?groupId=" + group.getId()
        );

        assertSingleEntry(body, timetable.getId());
    }

    @Test
    void shouldFilterTimetableByTeacher() {
        saveAnotherTimetable();

        JsonNode body = getTimetablePage(
                "?teacherId=" + teacher.getId()
        );

        assertSingleEntry(body, timetable.getId());
    }

    @Test
    void shouldFilterTimetableByCourse() {
        saveAnotherTimetable();

        JsonNode body = getTimetablePage(
                "?courseId=" + course.getId()
        );

        assertSingleEntry(body, timetable.getId());
    }

    @Test
    void shouldFilterTimetableByDateRange() {
        saveAnotherTimetable();

        OffsetDateTime from = startDate.plusMinutes(30);
        OffsetDateTime to = endDate.minusMinutes(30);

        JsonNode body = getTimetablePage(
                "?from=" + from + "&to=" + to
        );

        assertSingleEntry(body, timetable.getId());
    }

    @Test
    void shouldExcludeEntriesOutsideDateRange() {
        JsonNode body = getTimetablePage(
                "?from=" + endDate
                        + "&to=" + endDate.plusHours(2)
        );

        assertThat(body.get("content").size()).isZero();

        assertThat(body.get("totalElements").asLong())
                .isZero();
    }

    @Test
    void shouldFilterTimetableByMultipleParameters() {
        saveAnotherTimetable();

        // Same course and teacher, but different group
        assignCourse(anotherGroup, course);

        saveTimetable(
                anotherGroup,
                course,
                teacher,
                startDate,
                endDate
        );

        // Same group, but different course and teacher
        assignCourse(group, anotherCourse);

        saveTimetable(
                group,
                anotherCourse,
                anotherTeacher,
                startDate,
                endDate
        );

        JsonNode body = getTimetablePage(
                "?groupId=" + group.getId()
                        + "&teacherId=" + teacher.getId()
                        + "&courseId=" + course.getId()
                        + "&from=" + startDate.minusHours(1)
                        + "&to=" + endDate.plusHours(1)
        );

        assertSingleEntry(body, timetable.getId());
    }

    @Test
    void shouldRejectInvalidFilterDateRange() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        baseUrl + "/timetable"
                                + "?from=" + endDate
                                + "&to=" + startDate,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ==================== Pagination ====================

    @Test
    void shouldReturnPaginatedTimetable() {
        saveAnotherTimetable();

        saveTimetable(
                group,
                course,
                teacher,
                startDate.plusDays(2),
                endDate.plusDays(2)
        );

        saveTimetable(
                group,
                course,
                teacher,
                startDate.plusDays(3),
                endDate.plusDays(3)
        );

        JsonNode body = getTimetablePage(
                "?page=0&size=2"
        );

        assertThat(body.get("content").size()).isEqualTo(2);
        assertThat(body.get("totalElements").asLong()).isEqualTo(4);
        assertThat(body.get("totalPages").asInt()).isEqualTo(2);
        assertThat(body.get("number").asInt()).isZero();
        assertThat(body.get("size").asInt()).isEqualTo(2);
    }

    // ==================== Sorting ====================

    @Test
    void shouldSortTimetableByStartDate() {
        Timetable earlier = saveTimetable(
                group,
                course,
                teacher,
                startDate.minusDays(1),
                endDate.minusDays(1)
        );

        Timetable later = saveTimetable(
                group,
                course,
                teacher,
                startDate.plusDays(1),
                endDate.plusDays(1)
        );

        JsonNode body = getTimetablePage("");

        JsonNode content = body.get("content");

        assertThat(content.size()).isEqualTo(3);

        assertThat(content.get(0).get("id").asLong())
                .isEqualTo(earlier.getId());

        assertThat(content.get(1).get("id").asLong())
                .isEqualTo(timetable.getId());

        assertThat(content.get(2).get("id").asLong())
                .isEqualTo(later.getId());
    }
}