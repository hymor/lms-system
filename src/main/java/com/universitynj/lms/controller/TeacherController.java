package com.universitynj.lms.controller;

import com.universitynj.lms.dto.teacher.TeacherCreateDto;
import com.universitynj.lms.dto.teacher.TeacherResponseDto;
import com.universitynj.lms.dto.teacher.TeacherUpdateDto;
import com.universitynj.lms.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;


@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
@Tag(
        name = "Teachers",
        description = "Teacher management API"
)
public class TeacherController {

    private final TeacherService teacherService;

    @Operation(summary = "Create teacher")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeacherResponseDto create(
            @Valid @RequestBody TeacherCreateDto dto
            ) {
            return teacherService.create(dto);
    }

    @Operation(summary = "Get all teachers")
    @GetMapping
    public Page<TeacherResponseDto> getAllTeachers(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return teacherService.getAllTeachers(firstName,lastName,pageable);
    }

    @Operation(summary = "Get teacher by id")
    @GetMapping("/{id}")
    public TeacherResponseDto getTeacherById(@PathVariable Long id) {
        return teacherService.getTeacherById(id);
    }

    @Operation(summary = "Update teacher")
    @PutMapping("/{id}")
    public TeacherResponseDto updateTeacher(@PathVariable Long id, @Valid @RequestBody TeacherUpdateDto teacherUpdate) {
        return teacherService.update(id, teacherUpdate);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);

        return ResponseEntity.noContent().build();
    }
}
