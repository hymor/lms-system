package com.universitynj.lms.controller;

import com.universitynj.lms.dto.student.StudentCreateDto;
import com.universitynj.lms.dto.student.StudentResponseDto;
import com.universitynj.lms.dto.student.StudentUpdateDto;
import com.universitynj.lms.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.RequestBody;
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
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Tag(
        name = "Students",
        description = "Student management API"
)
public class StudentController {


    private final StudentService studentService;

    @Operation(summary = "Create student")
    @ApiResponse(responseCode = "201", description = "Student created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Group not found")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponseDto create(
            @Valid @RequestBody StudentCreateDto dto
            ) {
            return studentService.create(dto);
    }

    @Operation(summary = "Get all students")
    @ApiResponse(responseCode = "200", description = "Students retrieved")
    @GetMapping
    public Page<StudentResponseDto> getAllStudents(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return studentService.getAllStudents(firstName,lastName,pageable);
    }

    @Operation(summary = "Get student by id")
    @ApiResponse(responseCode = "200", description = "Student found")
    @ApiResponse(responseCode = "404", description = "Student not found")
    @GetMapping("/{id}")
    public StudentResponseDto getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @Operation(summary = "Update student")
    @ApiResponse(responseCode = "200", description = "Student updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Student or group not found")
    @PutMapping("/{id}")
    public StudentResponseDto updateStudent(@PathVariable Long id, @Valid @RequestBody StudentUpdateDto studentUpdate) {
        return studentService.update(id, studentUpdate);
    }

    @Operation(summary = "Delete student")
    @ApiResponse(responseCode = "204", description = "Student deleted")
    @ApiResponse(responseCode = "404", description = "Student not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }

}
