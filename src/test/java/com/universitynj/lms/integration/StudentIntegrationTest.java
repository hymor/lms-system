package com.universitynj.lms.integration;

import com.universitynj.lms.dto.student.StudentCreateDto;
import com.universitynj.lms.dto.student.StudentResponseDto;
import com.universitynj.lms.dto.student.StudentUpdateDto;

import com.universitynj.lms.entity.Group;
import com.universitynj.lms.entity.Student;

import com.universitynj.lms.repository.GroupRepository;
import com.universitynj.lms.repository.StudentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class StudentIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private GroupRepository groupRepository;

    private Group group;
    private Group anotherGroup;
    private Student student;

    @BeforeEach
    void setUp() {
        group = saveGroup("Java-101");
        anotherGroup = saveGroup("Spring-101");

        student = saveStudent("Peter", "Parker", group);
    }

    // ==================== Fixtures ====================

    private Group saveGroup(String name) {
        Group entity = new Group();
        entity.setName(name);

        return groupRepository.save(entity);
    }

    private Student saveStudent(
            String firstName,
            String lastName,
            Group... groups
    ) {
        Student entity = new Student();

        entity.setFirstName(firstName);
        entity.setLastName(lastName);

        for (Group studentGroup : groups) {
            entity.getGroups().add(studentGroup);
        }

        return studentRepository.save(entity);
    }

    private List<Long> findStudentGroupIds(Long studentId) {
        return jdbcTemplate.queryForList(
                """
                SELECT group_id
                FROM student_groups
                WHERE student_id = ?
                """,
                Long.class,
                studentId
        );
    }

    // ==================== Create ====================

    @Test
    void shouldCreateStudent() {
        StudentCreateDto dto = new StudentCreateDto(
                "Bruce",
                "Wayne",
                Set.of(group.getId())
        );

        ResponseEntity<StudentResponseDto> response =
                restTemplate.postForEntity(
                        baseUrl + "/students",
                        dto,
                        StudentResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        StudentResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isNotNull();
        assertThat(body.firstName()).isEqualTo("Bruce");
        assertThat(body.lastName()).isEqualTo("Wayne");

        assertThat(body.groupIds())
                .containsExactly(group.getId());

        Student saved = studentRepository.findById(body.id())
                .orElseThrow();

        assertThat(saved.getFirstName()).isEqualTo("Bruce");
        assertThat(saved.getLastName()).isEqualTo("Wayne");

        assertThat(findStudentGroupIds(body.id()))
                .containsExactly(group.getId());
    }

    @Test
    void shouldCreateStudentWithMultipleGroups() {
        StudentCreateDto dto = new StudentCreateDto(
                "Bruce",
                "Wayne",
                Set.of(group.getId(), anotherGroup.getId())
        );

        ResponseEntity<StudentResponseDto> response =
                restTemplate.postForEntity(
                        baseUrl + "/students",
                        dto,
                        StudentResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        StudentResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isNotNull();

        assertThat(body.groupIds())
                .containsExactlyInAnyOrder(
                        group.getId(),
                        anotherGroup.getId()
                );

        assertThat(findStudentGroupIds(body.id()))
                .containsExactlyInAnyOrder(
                        group.getId(),
                        anotherGroup.getId()
                );
    }

    // ==================== Read ====================

    @Test
    void shouldGetStudentById() {
        ResponseEntity<StudentResponseDto> response =
                restTemplate.getForEntity(
                        baseUrl + "/students/" + student.getId(),
                        StudentResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        StudentResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(student.getId());
        assertThat(body.firstName()).isEqualTo("Peter");
        assertThat(body.lastName()).isEqualTo("Parker");

        assertThat(body.groupIds())
                .containsExactly(group.getId());
    }

    @Test
    void shouldGetAllStudents() {
        saveStudent("Bruce", "Wayne", anotherGroup);

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/students",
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
    void shouldUpdateStudent() {
        StudentUpdateDto dto = new StudentUpdateDto(
                "Tony",
                "Stark",
                Set.of(group.getId())
        );

        ResponseEntity<StudentResponseDto> response =
                restTemplate.exchange(
                        baseUrl + "/students/" + student.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        StudentResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        StudentResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(student.getId());
        assertThat(body.firstName()).isEqualTo("Tony");
        assertThat(body.lastName()).isEqualTo("Stark");

        assertThat(body.groupIds())
                .containsExactly(group.getId());

        Student updated = studentRepository
                .findById(student.getId())
                .orElseThrow();

        assertThat(updated.getFirstName()).isEqualTo("Tony");
        assertThat(updated.getLastName()).isEqualTo("Stark");

        assertThat(findStudentGroupIds(student.getId()))
                .containsExactly(group.getId());
    }

    @Test
    void shouldUpdateStudentGroups() {
        StudentUpdateDto dto = new StudentUpdateDto(
                "Peter",
                "Parker",
                Set.of(anotherGroup.getId())
        );

        ResponseEntity<StudentResponseDto> response =
                restTemplate.exchange(
                        baseUrl + "/students/" + student.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        StudentResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        StudentResponseDto body = response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.groupIds())
                .containsExactly(anotherGroup.getId());

        assertThat(findStudentGroupIds(student.getId()))
                .containsExactly(anotherGroup.getId());

        assertThat(groupRepository.existsById(group.getId()))
                .isTrue();
    }

    // ==================== Delete ====================

    @Test
    void shouldDeleteStudent() {
        ResponseEntity<Void> response =
                restTemplate.exchange(
                        baseUrl + "/students/" + student.getId(),
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        Void.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(studentRepository.existsById(student.getId()))
                .isFalse();

        assertThat(findStudentGroupIds(student.getId()))
                .isEmpty();

        assertThat(groupRepository.existsById(group.getId()))
                .isTrue();
    }

    // ==================== Not found ====================

    @Test
    void shouldReturn404WhenStudentNotFound() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        baseUrl + "/students/" + Long.MAX_VALUE,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturn404WhenGroupNotFound() {
        StudentCreateDto dto = new StudentCreateDto(
                "Bruce",
                "Wayne",
                Set.of(group.getId(), Long.MAX_VALUE)
        );

        long countBefore = studentRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/students",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(studentRepository.count())
                .isEqualTo(countBefore);
    }

    // ==================== Validation ====================

    @Test
    void shouldRejectStudentWithoutGroups() {
        StudentCreateDto dto = new StudentCreateDto(
                "Bruce",
                "Wayne",
                Set.of()
        );

        long countBefore = studentRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/students",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(studentRepository.count())
                .isEqualTo(countBefore);
    }

    @Test
    void shouldRejectUpdateWithoutGroups() {
        StudentUpdateDto dto = new StudentUpdateDto(
                "Tony",
                "Stark",
                Set.of()
        );

        ResponseEntity<String> response =
                restTemplate.exchange(
                        baseUrl + "/students/" + student.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(findStudentGroupIds(student.getId()))
                .containsExactly(group.getId());

        Student unchanged = studentRepository
                .findById(student.getId())
                .orElseThrow();

        assertThat(unchanged.getFirstName()).isEqualTo("Peter");
        assertThat(unchanged.getLastName()).isEqualTo("Parker");
    }

    @Test
    void shouldReturn400WhenStudentNameIsInvalid() {
        StudentCreateDto dto = new StudentCreateDto(
                "",
                "Wayne",
                Set.of(group.getId())
        );

        long countBefore = studentRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/students",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(studentRepository.count())
                .isEqualTo(countBefore);
    }

    // ==================== Filtering ====================

    @Test
    void shouldFilterStudentsByFirstName() {
        saveStudent("Bruce", "Wayne", group);
        saveStudent("Tony", "Stark", anotherGroup);

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/students?firstName=peter",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        JsonNode content = body.get("content");

        assertThat(content.size()).isEqualTo(1);

        assertThat(content.get(0).get("firstName").asText())
                .isEqualTo("Peter");

        assertThat(content.get(0).get("lastName").asText())
                .isEqualTo("Parker");
    }

    @Test
    void shouldFilterStudentsByLastName() {
        saveStudent("Bruce", "Wayne", group);
        saveStudent("Tony", "Stark", anotherGroup);

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/students?lastName=wayne",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        JsonNode content = body.get("content");

        assertThat(content.size()).isEqualTo(1);

        assertThat(content.get(0).get("firstName").asText())
                .isEqualTo("Bruce");

        assertThat(content.get(0).get("lastName").asText())
                .isEqualTo("Wayne");
    }

    // ==================== Pagination ====================

    @Test
    void shouldReturnPaginatedStudents() {
        saveStudent("Bruce", "Wayne", group);
        saveStudent("Tony", "Stark", anotherGroup);
        saveStudent("Clark", "Kent", group);

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/students?page=0&size=2&sort=id,asc",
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
                .isEqualTo(student.getId());
    }
}