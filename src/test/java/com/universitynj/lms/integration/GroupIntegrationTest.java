package com.universitynj.lms.integration;

import com.universitynj.lms.dto.group.GroupCreateDto;
import com.universitynj.lms.dto.group.GroupResponseDto;
import com.universitynj.lms.dto.group.GroupUpdateDto;

import com.universitynj.lms.entity.Course;
import com.universitynj.lms.entity.Group;
import com.universitynj.lms.entity.Student;
import com.universitynj.lms.entity.Teacher;

import com.universitynj.lms.repository.CourseRepository;
import com.universitynj.lms.repository.GroupRepository;
import com.universitynj.lms.repository.StudentRepository;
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

class GroupIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private CourseRepository courseRepository;

    private Group group;

    @BeforeEach
    void setUp() {
        group = saveGroup("Java-101");
    }

    // ==================== Fixtures ====================

    private Group saveGroup(String name) {
        Group entity = new Group();
        entity.setName(name);

        return groupRepository.save(entity);
    }

    private Teacher saveTeacher() {
        Teacher teacher = new Teacher();
        teacher.setFirstName("John");
        teacher.setLastName("Smith");

        return teacherRepository.save(teacher);
    }

    private Course saveCourse() {
        Course course = new Course();
        course.setName("Java Core");
        course.setDescription("Java programming course");
        course.setTeacher(saveTeacher());

        return courseRepository.save(course);
    }

    private Student saveStudent(Group... groups) {
        Student student = new Student();
        student.setFirstName("Peter");
        student.setLastName("Parker");

        for (Group studentGroup : groups) {
            student.getGroups().add(studentGroup);
        }

        return studentRepository.save(student);
    }

    private void assignCourse(Long groupId, Long courseId) {
        jdbcTemplate.update(
                """
                INSERT INTO group_courses (group_id, course_id)
                VALUES (?, ?)
                """,
                groupId,
                courseId
        );
    }

    private long countGroupCourses(Long groupId, Long courseId) {
        return jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM group_courses
                WHERE group_id = ? AND course_id = ?
                """,
                Long.class,
                groupId,
                courseId
        );
    }

    private long countStudentGroups(Long studentId, Long groupId) {
        return jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM student_groups
                WHERE student_id = ? AND group_id = ?
                """,
                Long.class,
                studentId,
                groupId
        );
    }

    // ==================== CRUD ====================

    @Test
    void shouldCreateGroup() {
        GroupCreateDto dto = new GroupCreateDto("Spring-101");

        ResponseEntity<GroupResponseDto> response =
                restTemplate.postForEntity(
                        baseUrl + "/groups",
                        dto,
                        GroupResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        GroupResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isNotNull();
        assertThat(body.name()).isEqualTo("Spring-101");

        Group saved = groupRepository.findById(body.id())
                .orElseThrow();

        assertThat(saved.getName()).isEqualTo("Spring-101");
    }

    @Test
    void shouldGetGroupById() {
        ResponseEntity<GroupResponseDto> response =
                restTemplate.getForEntity(
                        baseUrl + "/groups/" + group.getId(),
                        GroupResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        GroupResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(group.getId());
        assertThat(body.name()).isEqualTo("Java-101");
    }

    @Test
    void shouldGetAllGroups() {
        saveGroup("Spring-101");

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/groups",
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

    @Test
    void shouldUpdateGroup() {
        GroupUpdateDto dto = new GroupUpdateDto("Java-Advanced");

        ResponseEntity<GroupResponseDto> response =
                restTemplate.exchange(
                        baseUrl + "/groups/" + group.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        GroupResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        GroupResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(group.getId());
        assertThat(body.name()).isEqualTo("Java-Advanced");

        Group updated = groupRepository.findById(group.getId())
                .orElseThrow();

        assertThat(updated.getName()).isEqualTo("Java-Advanced");
    }

    @Test
    void shouldDeleteGroup() {
        ResponseEntity<Void> response =
                restTemplate.exchange(
                        baseUrl + "/groups/" + group.getId(),
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        Void.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(groupRepository.existsById(group.getId()))
                .isFalse();
    }

    // ==================== Validation ====================

    @Test
    void shouldReturn404WhenGroupNotFound() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        baseUrl + "/groups/" + Long.MAX_VALUE,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturn400WhenGroupIsInvalid() {
        GroupCreateDto dto = new GroupCreateDto("");

        long countBefore = groupRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/groups",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(groupRepository.count())
                .isEqualTo(countBefore);
    }

    // ==================== Filtering ====================

    @Test
    void shouldFilterGroupsByName() {
        saveGroup("Spring-101");
        saveGroup("Python-101");

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/groups?name=java",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        JsonNode content = body.get("content");

        assertThat(content.size()).isEqualTo(1);

        assertThat(content.get(0).get("name").asText())
                .isEqualTo("Java-101");
    }

    // ==================== Group courses ====================

    @Test
    void shouldAssignCourseToGroup() {
        Course course = saveCourse();

        ResponseEntity<Void> response =
                restTemplate.exchange(
                        baseUrl + "/groups/" + group.getId()
                                + "/courses/" + course.getId(),
                        HttpMethod.PUT,
                        HttpEntity.EMPTY,
                        Void.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(countGroupCourses(group.getId(), course.getId()))
                .isEqualTo(1);
    }

    @Test
    void shouldGetGroupCourses() {
        Course course = saveCourse();

        assignCourse(group.getId(), course.getId());

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/groups/" + group.getId()
                                + "/courses",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.isArray()).isTrue();
        assertThat(body.size()).isEqualTo(1);

        assertThat(body.get(0).get("id").asLong())
                .isEqualTo(course.getId());

        assertThat(body.get(0).get("name").asText())
                .isEqualTo("Java Core");
    }

    @Test
    void shouldRemoveCourseFromGroup() {
        Course course = saveCourse();

        assignCourse(group.getId(), course.getId());

        ResponseEntity<Void> response =
                restTemplate.exchange(
                        baseUrl + "/groups/" + group.getId()
                                + "/courses/" + course.getId(),
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        Void.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(countGroupCourses(group.getId(), course.getId()))
                .isZero();

        assertThat(courseRepository.existsById(course.getId()))
                .isTrue();
    }

    // ==================== Business rules ====================

    @Test
    void shouldRejectDeletionWhenStudentHasOnlyOneGroup() {
        Student student = saveStudent(group);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        baseUrl + "/groups/" + group.getId(),
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        assertThat(groupRepository.existsById(group.getId()))
                .isTrue();

        assertThat(studentRepository.existsById(student.getId()))
                .isTrue();

        assertThat(countStudentGroups(student.getId(), group.getId()))
                .isEqualTo(1);
    }

    @Test
    void shouldDeleteGroupWhenStudentHasOtherGroups() {
        Group anotherGroup = saveGroup("Spring-101");

        Student student = saveStudent(group, anotherGroup);

        ResponseEntity<Void> response =
                restTemplate.exchange(
                        baseUrl + "/groups/" + group.getId(),
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        Void.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(groupRepository.existsById(group.getId()))
                .isFalse();

        assertThat(groupRepository.existsById(anotherGroup.getId()))
                .isTrue();

        assertThat(studentRepository.existsById(student.getId()))
                .isTrue();

        assertThat(countStudentGroups(student.getId(), group.getId()))
                .isZero();

        assertThat(countStudentGroups(
                student.getId(),
                anotherGroup.getId()
        )).isEqualTo(1);
    }
}