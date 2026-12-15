package com.universitynj.lms.mapper;

import com.universitynj.lms.dto.teacher.TeacherCreateDto;
import com.universitynj.lms.dto.teacher.TeacherResponseDto;
import com.universitynj.lms.dto.teacher.TeacherUpdateDto;
import com.universitynj.lms.entity.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TeacherMapper {
    @Mapping(target = "id", ignore = true)
    Teacher toEntity(TeacherCreateDto dto);

    TeacherResponseDto toResponse(Teacher teacher);

    @Mapping(target = "id", ignore = true)
    void updateEntity(
            TeacherUpdateDto dto,
            @MappingTarget Teacher teacher
    );
}
