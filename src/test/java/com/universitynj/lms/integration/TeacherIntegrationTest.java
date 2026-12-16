package com.universitynj.lms.integration;

import com.universitynj.lms.dto.teacher.TeacherCreateDto;
import com.universitynj.lms.dto.teacher.TeacherResponseDto;
import com.universitynj.lms.dto.teacher.TeacherUpdateDto;
import com.universitynj.lms.entity.Teacher;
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

class TeacherIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private TeacherRepository teacherRepository;

    private Teacher teacher;

    @BeforeEach
    void setUp() {
        teacher = saveTeacher("John", "Smith");
    }

    private Teacher saveTeacher(String firstName, String lastName) {
        Teacher entity = new Teacher();
        entity.setFirstName(firstName);
        entity.setLastName(lastName);

        return teacherRepository.save(entity);
    }
    @Test
    void shouldGetAllTeachers() {
        saveTeacher("Albert", "Einstein");

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/teachers",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.get("content").size()).isEqualTo(2);
        assertThat(body.get("totalElements").asLong()).isEqualTo(2);
    }
    @Test
    void shouldFilterTeachersByFirstName() {
        saveTeacher("Albert", "Einstein");
        saveTeacher("Isaac", "Newton");

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/teachers?firstName=albert",
                        JsonNode.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        JsonNode body = response.getBody();

        assertThat(body).isNotNull();

        JsonNode content = body.get("content");

        assertThat(content.size()).isEqualTo(1);

        assertThat(content.get(0).get("firstName").asText())
                .isEqualTo("Albert");

        assertThat(content.get(0).get("lastName").asText())
                .isEqualTo("Einstein");
    }
    @Test
    void shouldReturnPaginatedTeachers() {
        saveTeacher("Albert", "Einstein");
        saveTeacher("Isaac", "Newton");
        saveTeacher("Nikola", "Tesla");

        ResponseEntity<JsonNode> response =
                restTemplate.getForEntity(
                        baseUrl + "/teachers?page=0&size=2&sort=id,asc",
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
    }
    @Test
    void shouldCreateTeacher() {
        TeacherCreateDto dto = new TeacherCreateDto(
                "Albert",
                "Einstein"
        );

        ResponseEntity<TeacherResponseDto> response =
                restTemplate.postForEntity(
                        baseUrl + "/teachers",
                        dto,
                        TeacherResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        TeacherResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isNotNull();
        assertThat(body.firstName()).isEqualTo("Albert");
        assertThat(body.lastName()).isEqualTo("Einstein");

        Teacher saved = teacherRepository.findById(body.id())
                .orElseThrow();

        assertThat(saved.getFirstName()).isEqualTo("Albert");
        assertThat(saved.getLastName()).isEqualTo("Einstein");
    }

    @Test
    void shouldGetTeacherById() {
        ResponseEntity<TeacherResponseDto> response =
                restTemplate.getForEntity(
                        baseUrl + "/teachers/" + teacher.getId(),
                        TeacherResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        TeacherResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(teacher.getId());
        assertThat(body.firstName()).isEqualTo("John");
        assertThat(body.lastName()).isEqualTo("Smith");
    }

    @Test
    void shouldUpdateTeacher() {
        TeacherUpdateDto dto = new TeacherUpdateDto(
                "Isaac",
                "Newton"
        );

        ResponseEntity<TeacherResponseDto> response =
                restTemplate.exchange(
                        baseUrl + "/teachers/" + teacher.getId(),
                        HttpMethod.PUT,
                        new HttpEntity<>(dto),
                        TeacherResponseDto.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        TeacherResponseDto body = response.getBody();

        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(teacher.getId());
        assertThat(body.firstName()).isEqualTo("Isaac");
        assertThat(body.lastName()).isEqualTo("Newton");

        Teacher updated = teacherRepository
                .findById(teacher.getId())
                .orElseThrow();

        assertThat(updated.getFirstName()).isEqualTo("Isaac");
        assertThat(updated.getLastName()).isEqualTo("Newton");
    }

    @Test
    void shouldDeleteTeacher() {
        ResponseEntity<Void> response =
                restTemplate.exchange(
                        baseUrl + "/teachers/" + teacher.getId(),
                        HttpMethod.DELETE,
                        HttpEntity.EMPTY,
                        Void.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NO_CONTENT);

        assertThat(teacherRepository.existsById(teacher.getId()))
                .isFalse();
    }

    @Test
    void shouldReturn404WhenTeacherNotFound() {
        ResponseEntity<String> response =
                restTemplate.getForEntity(
                        baseUrl + "/teachers/" + Long.MAX_VALUE,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturn400WhenTeacherIsInvalid() {
        TeacherCreateDto dto = new TeacherCreateDto(
                "",
                "Smith"
        );

        long countBefore = teacherRepository.count();

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        baseUrl + "/teachers",
                        dto,
                        String.class
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(teacherRepository.count())
                .isEqualTo(countBefore);
    }
}