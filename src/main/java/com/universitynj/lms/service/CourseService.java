package com.universitynj.lms.service;

import com.universitynj.lms.dto.course.CourseCreateDto;
import com.universitynj.lms.dto.course.CourseResponseDto;
import com.universitynj.lms.dto.course.CourseUpdateDto;
import com.universitynj.lms.entity.Course;
import com.universitynj.lms.entity.Group;
import com.universitynj.lms.entity.Student;
import com.universitynj.lms.entity.Teacher;
import com.universitynj.lms.exception.CourseNotFoundException;
import com.universitynj.lms.exception.GroupDeletionException;
import com.universitynj.lms.exception.TeacherNotFoundException;
import com.universitynj.lms.mapper.CourseMapper;
import com.universitynj.lms.repository.CourseRepository;
import com.universitynj.lms.repository.StudentRepository;
import com.universitynj.lms.repository.TeacherRepository;
import com.universitynj.lms.specification.CourseSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseMapper courseMapper;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;

    private Teacher findTeacher(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new TeacherNotFoundException(id));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
    }

    @Transactional
    public CourseResponseDto create(CourseCreateDto dto) {

        Teacher teacher = findTeacher(dto.teacherId());

        Course course = courseMapper.toEntity(dto);

        course.setTeacher(teacher);

        Course savedCourse = courseRepository.save(course);

        return courseMapper.toResponse(savedCourse);
    }

    @Transactional(readOnly = true)
    public Page<CourseResponseDto> getAllCourses(
            String name,
            String description,
            Pageable pageable
    ) {
        Specification<Course> spec = Specification.unrestricted();

        if (name != null && !name.isBlank()) {
            spec = spec.and(CourseSpecification.hasName(name));
        }

        if (description != null && !description.isBlank()) {
            spec = spec.and(CourseSpecification.hasDescription(description));
        }

        return courseRepository.findAll(spec, pageable)
                .map(courseMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CourseResponseDto getCourseById(Long id) {
        return courseMapper.toResponse(findCourse(id));
    }

    @Transactional
    public CourseResponseDto update(Long id, CourseUpdateDto dto) {
        Course course = findCourse(id);
        Teacher teacher = findTeacher(dto.teacherId());
        course.setTeacher(teacher);
        courseMapper.updateEntity(dto,course);
        return courseMapper.toResponse(course);

    }

    @Transactional
    public void deleteCourse(Long id) {
        Course course = findCourse(id);
        courseRepository.delete(course);
    }

}
