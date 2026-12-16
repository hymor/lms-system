package com.universitynj.lms.mapper;

import com.universitynj.lms.dto.student.StudentCreateDto;
import com.universitynj.lms.dto.student.StudentResponseDto;
import com.universitynj.lms.dto.student.StudentUpdateDto;
import com.universitynj.lms.entity.Group;
import com.universitynj.lms.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface StudentMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "groups", ignore = true)
    Student toEntity(StudentCreateDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "groups", ignore = true)
    void updateEntity(
            StudentUpdateDto dto,
            @MappingTarget Student student
    );

    @Mapping(source = "groups", target = "groupIds")
    StudentResponseDto toResponse(Student student);

    default Set<Long> mapGroupsToIds(Set<Group> groups) {
        return groups.stream()
                .map(Group::getId)
                .collect(Collectors.toSet());
    }
}


