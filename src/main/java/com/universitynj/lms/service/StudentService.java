package com.universitynj.lms.service;

import com.universitynj.lms.dto.student.StudentCreateDto;
import com.universitynj.lms.dto.student.StudentResponseDto;
import com.universitynj.lms.dto.student.StudentUpdateDto;
import com.universitynj.lms.entity.Group;
import com.universitynj.lms.entity.Student;

import com.universitynj.lms.exception.GroupNotFoundException;
import com.universitynj.lms.exception.StudentNotFoundException;
import com.universitynj.lms.mapper.GroupMapper;
import com.universitynj.lms.mapper.StudentMapper;
import com.universitynj.lms.repository.GroupRepository;
import com.universitynj.lms.repository.StudentRepository;

import com.universitynj.lms.specification.StudentSpecification;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentMapper studentMapper;
    private final StudentRepository studentRepository;
    private final GroupRepository groupRepository;
    private final GroupMapper groupMapper;

    private Set<Group> findGroupsOrThrow(Set<Long> groupIds) {
        List<Group> groups = groupRepository.findAllById(groupIds);

        Set<Long> foundIds = groups.stream()
                .map(Group::getId)
                .collect(Collectors.toSet());

        for (Long id : groupIds) {
            if (!foundIds.contains(id)) {
                throw new GroupNotFoundException(id);
            }
        }

        return new HashSet<>(groups);
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    @Transactional
    public StudentResponseDto create(StudentCreateDto dto) {
        Set<Group> groups = findGroupsOrThrow(dto.groupIds());

        Student student = studentMapper.toEntity(dto);

        student.setGroups(groups);

        Student savedStudent = studentRepository.save(student);

        return studentMapper.toResponse(savedStudent);
    }

    @Transactional(readOnly = true)
    public Page<StudentResponseDto> getAllStudents(
            String firstName,
            String lastName,
            Pageable pageable
    ) {
        Specification<Student> spec = Specification.unrestricted();

        if (firstName != null && !firstName.isBlank()) {
            spec = spec.and(StudentSpecification.hasFirstName(firstName));
        }

        if (lastName != null && !lastName.isBlank()) {
            spec = spec.and(StudentSpecification.hasLastName(lastName));
        }

        return studentRepository.findAll(spec, pageable)
                .map(studentMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public StudentResponseDto getStudentById(Long id) {
        return studentMapper.toResponse(findStudentOrThrow(id));
    }

    @Transactional
    public StudentResponseDto update(Long id, StudentUpdateDto dto) {

        Student student = findStudentOrThrow(id);

        Set<Group> groups = findGroupsOrThrow(dto.groupIds());

        studentMapper.updateEntity(dto, student);

        student.getGroups().clear();
        student.getGroups().addAll(groups);

        return studentMapper.toResponse(student);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = findStudentOrThrow(id);

        studentRepository.delete(student);
    }


}
