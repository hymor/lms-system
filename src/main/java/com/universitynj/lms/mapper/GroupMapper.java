package com.universitynj.lms.mapper;

import com.universitynj.lms.dto.group.GroupCreateDto;
import com.universitynj.lms.dto.group.GroupResponseDto;
import com.universitynj.lms.dto.group.GroupUpdateDto;
import com.universitynj.lms.entity.Group;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface GroupMapper {
    @Mapping(target = "id", ignore = true)
    Group toEntity(GroupCreateDto dto);

    GroupResponseDto toResponse(Group group);

    @Mapping(target = "id", ignore = true)
    void updateEntity(
            GroupUpdateDto dto,
            @MappingTarget Group group
    );
}
