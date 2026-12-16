package com.universitynj.lms.controller;

import com.universitynj.lms.dto.course.CourseResponseDto;
import com.universitynj.lms.dto.group.GroupCreateDto;
import com.universitynj.lms.dto.group.GroupResponseDto;
import com.universitynj.lms.dto.group.GroupUpdateDto;
import com.universitynj.lms.service.GroupService;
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

import java.util.List;

@RestController
@RequestMapping("/api/v1/groups")
@RequiredArgsConstructor
@Tag(
        name = "Groups",
        description = "Group management API"
)
public class GroupController {


    private final GroupService groupService;

    @Operation(summary = "Create group")
    @ApiResponse(responseCode = "201", description = "Group created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupResponseDto create(
            @Valid @RequestBody GroupCreateDto dto
    ) {
        return groupService.create(dto);
    }

    @Operation(summary = "Get all groups")
    @ApiResponse(responseCode = "200", description = "Groups retrieved")
    @GetMapping
    public Page<GroupResponseDto> getAllGroups(
            @RequestParam(required = false) String name,
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return groupService.getAllGroups(name,pageable);
    }

    @Operation(summary = "Get group by id")
    @ApiResponse(responseCode = "200", description = "Group found")
    @ApiResponse(responseCode = "404", description = "Group not found")
    @GetMapping("/{id}")
    public GroupResponseDto getGroupById(@PathVariable Long id) {
        return groupService.getGroupById(id);
    }

    @Operation(summary = "Update group")
    @ApiResponse(responseCode = "200", description = "Group updated")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Group not found")
    @PutMapping("/{id}")
    public GroupResponseDto updateGroup(@PathVariable Long id, @Valid @RequestBody GroupUpdateDto groupUpdate) {
        return groupService.update(id, groupUpdate);
    }

    @Operation(summary = "Delete group")
    @ApiResponse(responseCode = "204", description = "Group deleted")
    @ApiResponse(responseCode = "404", description = "Group not found")
    @ApiResponse(responseCode = "409", description = "Students cannot be left without a group")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long id) {
        groupService.deleteGroup(id);

        return ResponseEntity.noContent().build();
    }


    @Operation(summary = "Get group courses")
    @ApiResponse(responseCode = "200", description = "Group courses retrieved")
    @ApiResponse(responseCode = "404", description = "Group not found")
    @GetMapping("/{groupId}/courses")
    public List<CourseResponseDto> getGroupCourses(
            @PathVariable Long groupId
    ) {
        return groupService.getGroupCourses(groupId);
    }

    @Operation(summary = "Assign course to group")
    @ApiResponse(responseCode = "204", description = "Course assigned")
    @ApiResponse(responseCode = "404", description = "Group or course not found")
    @PutMapping("/{groupId}/courses/{courseId}")
    public ResponseEntity<Void> addCourse(
            @PathVariable Long groupId,
            @PathVariable Long courseId
    ) {
        groupService.addCourse(groupId, courseId);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Remove course from group")
    @ApiResponse(responseCode = "204", description = "Course removed")
    @ApiResponse(responseCode = "404", description = "Group or course not found")
    @DeleteMapping("/{groupId}/courses/{courseId}")
    public ResponseEntity<Void> removeCourse(
            @PathVariable Long groupId,
            @PathVariable Long courseId
    ) {
        groupService.removeCourse(groupId, courseId);

        return ResponseEntity.noContent().build();
    }
}
