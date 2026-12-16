package com.universitynj.lms.integration;

import com.universitynj.lms.dto.course.CourseCreateDto;
import com.universitynj.lms.dto.course.CourseResponseDto;
import com.universitynj.lms.dto.course.CourseUpdateDto;

import com.universitynj.lms.entity.Course;
import com.universitynj.lms.entity.Teacher;

import com.universitynj.lms.repository.CourseRepository;
import com.universitynj.lms.repository.TeacherRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import tools.jackson.databind.JsonNode;

import static org.assertj.core.api.Assertions.assertThat;

class CourseIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    private Teacher teacher;
    private Teacher anotherTeacher;
    private Course course;

    @BeforeEach
    void setUp() {
        teacher = saveTeacher("John", "Smith");
        anotherTeacher = saveTeacher("Albert", "Einstein");

        course = saveCourse(
                "Java Core",
                "Java programming fundamentals",
                teacher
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

    private Course saveCourse(
            String name,
            String description,
            Teacher teacher
    ) {
        Course entity = new Course();
        entity.setName(name);
        entity.setDescription(description);
        entity.setTeacher(teacher);

        return courseRepository.save(entity);
    }

    private Long findCourseTeacherId(Long courseId) {
        return jdbcTemplate.queryForObject(
                """
                SELECT teacher_id
                FROM courses
                WHERE id = ?
                """,
                Long.class,
                courseId
        );
    }

    // ==================== Create ====================

    @Test
    void shouldCreateCourse() {
        CourseCreateDto dto = new CourseCreateDto(
                "Spring Boot",
                "Backend development",
                teacher.getId()
        );

        ResponseEntity<CourseResponseDto> response =
                restTemplate.postForEntity(
                        baseUrl + "/courses",
                        dto,
                        CourseResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        CourseResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isNotNull();
        assertThat(body.name()).isEqualTo("Spring Boot");
        assertThat(body.description())
                .isEqualTo("Backend development");

        assertThat(body.teacherId())
                .isEqualTo(teacher.getId());

        Course saved = courseRepository.findById(body.id())
                .orElseThrow();

        assertThat(saved.getName()).isEqualTo("Spring Boot");
        assertThat(saved.getDescription())
                .isEqualTo("Backend development");

        assertThat(findCourseTeacherId(body.id()))
                .isEqualTo(teacher.getId());
    }

    // ==================== Read ====================

    @Test
    void shouldGetCourseById() {
        ResponseEntity<CourseResponseDto> response =
                restTemplate.getForEntity(
                        baseUrl + "/courses/" + course.getId(),
                        CourseResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        CourseResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(course.getId());
        assertThat(body.name()).isEqualTo("Java Core");
        assertThat(body.description())
                .isEqualTo("Java programming fundamentals");

        assertThat(body.teacherId())
                .isEqualTo(teacher.getId());
    }

    @Test
    void shouldGetAllCourses() {
        saveCourse(
                "Spring Boot",
                "Backend development",
                anotherTeacher
        );

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/courses",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.get("content").size()).isEqualTo(2);
        assertThat(body.get("totalElements").asLong())
                .isEqualTo(2);
    }

    // ==================== Update ====================

    @Test
    void shouldUpdateCourse() {
        CourseUpdateDto dto = new CourseUpdateDto(
                "Advanced Java",
                "Advanced programming concepts",
                teacher.getId()
        );

        ResponseEntity<CourseResponseDto> response =
                restTemplate.exchange(
                        baseUrl + "/courses/" + course.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        CourseResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        CourseResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(course.getId());
        assertThat(body.name()).isEqualTo("Advanced Java");
        assertThat(body.description())
                .isEqualTo("Advanced programming concepts");

        assertThat(body.teacherId())
                .isEqualTo(teacher.getId());

        Course updated = courseRepository
                .findById(course.getId())
                .orElseThrow();

        assertThat(updated.getName())
                .isEqualTo("Advanced Java");

        assertThat(updated.getDescription())
                .isEqualTo("Advanced programming concepts");

        assertThat(findCourseTeacherId(course.getId()))
                .isEqualTo(teacher.getId());
    }

    @Test
    void shouldChangeCourseTeacher() {
        CourseUpdateDto dto = new CourseUpdateDto(
                course.getName(),
                course.getDescription(),
                anotherTeacher.getId()
        );

        ResponseEntity<CourseResponseDto> response =
                restTemplate.exchange(
                        baseUrl + "/courses/" + course.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        CourseResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        CourseResponseDto body = response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.teacherId())
                .isEqualTo(anotherTeacher.getId());

        assertThat(findCourseTeacherId(course.getId()))
                .isEqualTo(anotherTeacher.getId());

        assertThat(teacherRepository.existsById(teacher.getId()))
                .isTrue();
    }

    // ==================== Delete ====================

    @Test
    void shouldDeleteCourse() {
        ResponseEntity<Void> response =
                restTemplate.exchange(
                        baseUrl + "/courses/" + course.getId(),
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        Void.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(courseRepository.existsById(course.getId()))
                .isFalse();

        assertThat(teacherRepository.existsById(teacher.getId()))
                .isTrue();
    }

    // ==================== Not found ====================

    @Test
    void shouldReturn404WhenCourseNotFound() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        baseUrl + "/courses/" + Long.MAX_VALUE,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldRejectCreationWithUnknownTeacher() {
        CourseCreateDto dto = new CourseCreateDto(
                "Spring Boot",
                "Backend development",
                Long.MAX_VALUE
        );

        long countBefore = courseRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/courses",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(courseRepository.count())
                .isEqualTo(countBefore);
    }

    @Test
    void shouldRejectUpdateWithUnknownTeacher() {
        CourseUpdateDto dto = new CourseUpdateDto(
                "Modified course",
                "Modified description",
                Long.MAX_VALUE
        );

        ResponseEntity<String> response =
                restTemplate.exchange(
                        baseUrl + "/courses/" + course.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        Course unchanged = courseRepository
                .findById(course.getId())
                .orElseThrow();

        assertThat(unchanged.getName())
                .isEqualTo("Java Core");

        assertThat(unchanged.getDescription())
                .isEqualTo("Java programming fundamentals");

        assertThat(findCourseTeacherId(course.getId()))
                .isEqualTo(teacher.getId());
    }

    // ==================== Validation ====================

    @Test
    void shouldRejectInvalidCourseCreation() {
        CourseCreateDto dto = new CourseCreateDto(
                "",
                "Backend development",
                teacher.getId()
        );

        long countBefore = courseRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/courses",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(courseRepository.count())
                .isEqualTo(countBefore);
    }

    @Test
    void shouldRejectInvalidCourseUpdate() {
        CourseUpdateDto dto = new CourseUpdateDto(
                "Modified course",
                "",
                anotherTeacher.getId()
        );

        ResponseEntity<String> response =
                restTemplate.exchange(
                        baseUrl + "/courses/" + course.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        Course unchanged = courseRepository
                .findById(course.getId())
                .orElseThrow();

        assertThat(unchanged.getName())
                .isEqualTo("Java Core");

        assertThat(unchanged.getDescription())
                .isEqualTo("Java programming fundamentals");

        assertThat(findCourseTeacherId(course.getId()))
                .isEqualTo(teacher.getId());
    }

    // ==================== Filtering ====================

    @Test
    void shouldFilterCoursesByName() {
        saveCourse(
                "Spring Boot",
                "Backend development",
                teacher
        );

        saveCourse(
                "Python",
                "Data analysis",
                anotherTeacher
        );

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/courses?name=java",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        JsonNode content = body.get("content");

        assertThat(content.size()).isEqualTo(1);

        assertThat(content.get(0).get("name").asText())
                .isEqualTo("Java Core");
    }

    @Test
    void shouldFilterCoursesByDescription() {
        saveCourse(
                "Spring Boot",
                "Backend development",
                teacher
        );

        saveCourse(
                "Python",
                "Data analysis",
                anotherTeacher
        );

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/courses?description=backend",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        JsonNode content = body.get("content");

        assertThat(content.size()).isEqualTo(1);

        assertThat(content.get(0).get("name").asText())
                .isEqualTo("Spring Boot");

        assertThat(content.get(0).get("description").asText())
                .isEqualTo("Backend development");
    }

    // ==================== Pagination ====================

    @Test
    void shouldReturnPaginatedCourses() {
        saveCourse(
                "Spring Boot",
                "Backend development",
                teacher
        );

        saveCourse(
                "Python",
                "Data analysis",
                anotherTeacher
        );

        saveCourse(
                "SQL",
                "Database fundamentals",
                teacher
        );

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/courses?page=0&size=2&sort=id,asc",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.get("content").size()).isEqualTo(2);
        assertThat(body.get("totalElements").asLong()).isEqualTo(4);
        assertThat(body.get("totalPages").asInt()).isEqualTo(2);
        assertThat(body.get("number").asInt()).isZero();
        assertThat(body.get("size").asInt()).isEqualTo(2);

        assertThat(body.get("content").get(0).get("id").asLong())
                .isEqualTo(course.getId());
    }
}