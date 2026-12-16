package com.universitynj.lms.mapper;

import com.universitynj.lms.dto.timetable.TimetableCreateDto;
import com.universitynj.lms.dto.timetable.TimetableResponseDto;
import com.universitynj.lms.dto.timetable.TimetableUpdateDto;
import com.universitynj.lms.entity.Timetable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TimetableMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "group", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    Timetable toEntity(TimetableCreateDto dto);

    @Mapping(source = "group.id", target = "groupId")
    @Mapping(source = "course.id", target = "courseId")
    @Mapping(source = "teacher.id", target = "teacherId")
    TimetableResponseDto toResponse(Timetable timetable);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "group", ignore = true)
    @Mapping(target = "course", ignore = true)
    @Mapping(target = "teacher", ignore = true)
    void updateEntity(
            TimetableUpdateDto dto,
            @MappingTarget Timetable timetable
    );
}
