package com.universitynj.lms.mapper;


import com.universitynj.lms.dto.course.CourseCreateDto;
import com.universitynj.lms.dto.course.CourseResponseDto;
import com.universitynj.lms.dto.course.CourseUpdateDto;
import com.universitynj.lms.entity.Course;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    Course toEntity(CourseCreateDto dto);

    @Mapping(source = "teacher.id", target = "teacherId")
    CourseResponseDto toResponse(Course course);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    void updateEntity(
            CourseUpdateDto dto,
            @MappingTarget Course course
    );
}
