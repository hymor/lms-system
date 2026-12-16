package com.universitynj.lms.controller;

import com.universitynj.lms.dto.course.*;
import com.universitynj.lms.service.CourseService;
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
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
@Tag(
        name = "Courses",
        description = "Course management API"
)
public class CourseController {

    private final CourseService courseService;

    @Operation(summary = "Create course")
    @ApiResponse(responseCode = "201", description = "Course created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Teacher not found")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponseDto create(
            @Valid @RequestBody CourseCreateDto dto
    ) {
        return courseService.create(dto);
    }

    @Operation(summary = "Get all courses")
    @ApiResponse(responseCode = "200", description = "Courses retrieved")
    @GetMapping
    public Page<CourseResponseDto> getAllCourses(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @ParameterObject
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return courseService.getAllCourses(name, description, pageable);
    }

    @Operation(summary = "Get course by id")
    @ApiResponse(responseCode = "200", description = "Course found")
    @ApiResponse(responseCode = "404", description = "Course not found")
    @GetMapping("/{id}")
    public CourseResponseDto getCourseById(
            @PathVariable Long id
    ) {
        return courseService.getCourseById(id);
    }

    @Operation(summary = "Update course")
    @ApiResponse(responseCode = "200", description = "Course updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Course or teacher not found")
    @PutMapping("/{id}")
    public CourseResponseDto updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CourseUpdateDto courseUpdate
    ) {
        return courseService.update(id, courseUpdate);
    }

    @Operation(summary = "Delete course")
    @ApiResponse(responseCode = "204", description = "Course deleted")
    @ApiResponse(responseCode = "404", description = "Course not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(
            @PathVariable Long id
    ) {
        courseService.deleteCourse(id);

        return ResponseEntity.noContent().build();
    }
}