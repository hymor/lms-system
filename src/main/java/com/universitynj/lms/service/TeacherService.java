package com.universitynj.lms.service;

import com.universitynj.lms.dto.teacher.TeacherCreateDto;
import com.universitynj.lms.dto.teacher.TeacherResponseDto;
import com.universitynj.lms.dto.teacher.TeacherUpdateDto;
import com.universitynj.lms.entity.Teacher;
import com.universitynj.lms.exception.TeacherNotFoundException;
import com.universitynj.lms.mapper.TeacherMapper;
import com.universitynj.lms.repository.TeacherRepository;
import com.universitynj.lms.specification.TeacherSpecification;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TeacherService {
    private final TeacherMapper teacherMapper;
    private final TeacherRepository teacherRepository;

    private Teacher findTeacherOrThrow(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new TeacherNotFoundException(id));
    }

    @Transactional
    public TeacherResponseDto create(TeacherCreateDto dto) {
        Teacher teacher = teacherMapper.toEntity(dto);

        Teacher savedTeacher = teacherRepository.save(teacher);

        return teacherMapper.toResponse(savedTeacher);
    }

    @Transactional(readOnly = true)
    public Page<TeacherResponseDto> getAllTeachers(
            String firstName,
            String lastName,
            Pageable pageable
    ) {
        Specification<Teacher> spec = Specification.unrestricted();

        if (firstName != null && !firstName.isBlank()) {
            spec = spec.and(TeacherSpecification.hasFirstName(firstName));
        }

        if (lastName != null && !lastName.isBlank()) {
            spec = spec.and(TeacherSpecification.hasLastName(lastName));
        }

        return teacherRepository.findAll(spec, pageable)
                .map(teacherMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public TeacherResponseDto getTeacherById(Long id) {
        return teacherMapper.toResponse(findTeacherOrThrow(id));
    }

    @Transactional
    public TeacherResponseDto update(Long id, TeacherUpdateDto dto) {
        Teacher teacher = findTeacherOrThrow(id);
        teacherMapper.updateEntity(dto,teacher);
        return teacherMapper.toResponse(teacher);
    }

    @Transactional
    public void deleteTeacher(Long id) {
        Teacher teacher = findTeacherOrThrow(id);

        teacherRepository.delete(teacher);
    }

}
