package com.universitynj.lms.service;


import com.universitynj.lms.dto.course.CourseResponseDto;
import com.universitynj.lms.dto.group.GroupCreateDto;
import com.universitynj.lms.dto.group.GroupResponseDto;
import com.universitynj.lms.dto.group.GroupUpdateDto;
import com.universitynj.lms.entity.Course;
import com.universitynj.lms.entity.Group;
import com.universitynj.lms.entity.Student;
import com.universitynj.lms.exception.CourseNotFoundException;
import com.universitynj.lms.exception.GroupDeletionException;
import com.universitynj.lms.exception.GroupNotFoundException;
import com.universitynj.lms.mapper.CourseMapper;
import com.universitynj.lms.mapper.GroupMapper;
import com.universitynj.lms.repository.CourseRepository;
import com.universitynj.lms.repository.GroupRepository;
import com.universitynj.lms.repository.StudentRepository;
import com.universitynj.lms.specification.GroupSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GroupService {

    private final GroupMapper groupMapper;
    private final GroupRepository groupRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
    }

    private Group findGroupOrThrow(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new GroupNotFoundException(id));
    }

    @Transactional
    public GroupResponseDto create(GroupCreateDto dto) {
        Group group = groupMapper.toEntity(dto);

        Group savedGroup = groupRepository.save(group);

        return groupMapper.toResponse(savedGroup);
    }

    @Transactional(readOnly = true)
    public Page<GroupResponseDto> getAllGroups(
            String name,
            Pageable pageable
    ) {
        Specification<Group> spec = Specification.unrestricted();

        if (name != null && !name.isBlank()) {
            spec = spec.and(GroupSpecification.hasName(name));
        }

        return groupRepository.findAll(spec, pageable)
                .map(groupMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public GroupResponseDto getGroupById(Long id) {
        return groupMapper.toResponse(findGroupOrThrow(id));
    }

    @Transactional
    public GroupResponseDto update(Long id, GroupUpdateDto dto) {
        Group group = findGroupOrThrow(id);
        groupMapper.updateEntity(dto,group);
        return groupMapper.toResponse(group);
    }


    @Transactional
    public void addCourse(Long groupId, Long courseId) {
        Group group = findGroupOrThrow(groupId);
        Course course = findCourseOrThrow(courseId);

        group.getCourses().add(course);
    }

    @Transactional
    public void removeCourse(Long groupId, Long courseId) {
        Group group = findGroupOrThrow(groupId);
        Course course = findCourseOrThrow(courseId);

        group.getCourses().remove(course);
    }

    @Transactional(readOnly = true)
    public List<CourseResponseDto> getGroupCourses(Long groupId) {
        Group group = findGroupOrThrow(groupId);

        return group.getCourses()
                .stream()
                .map(courseMapper::toResponse)
                .toList();
    }


    @Transactional
    public void deleteGroup(Long id) {
        List<Student> students = studentRepository.findAllByGroups_Id(id);
        Group group = findGroupOrThrow(id);

        boolean hasStudentsWithOnlyOneGroup = students.stream()
                .anyMatch(s -> s.getGroups().size() == 1);

        if (hasStudentsWithOnlyOneGroup) {
            throw new GroupDeletionException(id);
        }

        students.forEach(student -> student.getGroups().remove(group));

        studentRepository.flush();
        groupRepository.delete(group);
    }
}
