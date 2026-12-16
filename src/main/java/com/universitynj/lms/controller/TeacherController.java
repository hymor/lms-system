package com.universitynj.lms.controller;

import com.universitynj.lms.dto.teacher.TeacherCreateDto;
import com.universitynj.lms.dto.teacher.TeacherResponseDto;
import com.universitynj.lms.dto.teacher.TeacherUpdateDto;
import com.universitynj.lms.service.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/teachers")
@RequiredArgsConstructor
@Tag(
        name = "Teachers",
        description = "Teacher management API"
)
public class TeacherController {

    private final TeacherService teacherService;

    @Operation(summary = "Create teacher")
    @ApiResponse(responseCode = "201", description = "Teacher created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TeacherResponseDto create(
            @Valid @RequestBody TeacherCreateDto dto
            ) {
            return teacherService.create(dto);
    }

    @Operation(summary = "Get all teachers")
    @ApiResponse(responseCode = "200", description = "Teachers retrieved")
    @GetMapping
    public Page<TeacherResponseDto> getAllTeachers(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return teacherService.getAllTeachers(firstName,lastName,pageable);
    }

    @Operation(summary = "Get teacher by id")
    @ApiResponse(responseCode = "200", description = "Teacher found")
    @ApiResponse(responseCode = "404", description = "Teacher not found")
    @GetMapping("/{id}")
    public TeacherResponseDto getTeacherById(@PathVariable Long id) {
        return teacherService.getTeacherById(id);
    }

    @Operation(summary = "Update teacher")
    @ApiResponse(responseCode = "200", description = "Teacher updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Teacher not found")
    @PutMapping("/{id}")
    public TeacherResponseDto updateTeacher(@PathVariable Long id, @Valid @RequestBody TeacherUpdateDto teacherUpdate) {
        return teacherService.update(id, teacherUpdate);
    }

    @Operation(summary = "Delete teacher")
    @ApiResponse(responseCode = "204", description = "Teacher deleted")
    @ApiResponse(responseCode = "404", description = "Teacher not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);

        return ResponseEntity.noContent().build();
    }
}
