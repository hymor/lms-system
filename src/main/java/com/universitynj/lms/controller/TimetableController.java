package com.universitynj.lms.controller;

import com.universitynj.lms.dto.timetable.TimetableCreateDto;
import com.universitynj.lms.dto.timetable.TimetableResponseDto;
import com.universitynj.lms.dto.timetable.TimetableUpdateDto;
import com.universitynj.lms.service.TimetableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/v1/timetable")
@RequiredArgsConstructor
@Tag(
        name = "Timetable",
        description = "Timetable management API"
)
public class TimetableController {

    private final TimetableService timetableService;

    @Operation(summary = "Create timetable entry")
    @ApiResponse(responseCode = "201", description = "Entry created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Group or course not found")
    @ApiResponse(responseCode = "409", description = "Course not assigned to group")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TimetableResponseDto create(
            @Valid @RequestBody TimetableCreateDto dto
    ) {
        return timetableService.create(dto);
    }

    @Operation(summary = "Get timetable with filters")
    @ApiResponse(responseCode = "200", description = "Timetable returned")
    @ApiResponse(responseCode = "400", description = "Invalid parameters")
    @GetMapping
    public Page<TimetableResponseDto> getAllTimetables(

            @RequestParam(required = false)
            Long groupId,

            @RequestParam(required = false)
            Long teacherId,

            @RequestParam(required = false)
            Long courseId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime from,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            OffsetDateTime to,

            @ParameterObject
            @PageableDefault(size = 20, sort = {"startDate", "id"})
            Pageable pageable
    ) {
        return timetableService.getAllTimetables(
                groupId,
                teacherId,
                courseId,
                from,
                to,
                pageable
        );
    }

    @Operation(summary = "Get timetable entry by id")
    @ApiResponse(responseCode = "200", description = "Entry returned")
    @ApiResponse(responseCode = "404", description = "Entry not found")
    @GetMapping("/{id}")
    public TimetableResponseDto getTimetableById(
            @PathVariable Long id
    ) {
        return timetableService.getTimetableById(id);
    }

    @Operation(summary = "Update timetable entry")
    @ApiResponse(responseCode = "200", description = "Entry updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Entry, group or course not found")
    @ApiResponse(responseCode = "409", description = "Course not assigned to group")
    @PutMapping("/{id}")
    public TimetableResponseDto update(
            @PathVariable Long id,
            @Valid @RequestBody TimetableUpdateDto dto
    ) {
        return timetableService.update(id, dto);
    }

    @Operation(summary = "Delete timetable entry")
    @ApiResponse(responseCode = "204", description = "Entry deleted")
    @ApiResponse(responseCode = "404", description = "Entry not found")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTimetable(
            @PathVariable Long id
    ) {
        timetableService.deleteTimetable(id);

        return ResponseEntity.noContent().build();
    }
}