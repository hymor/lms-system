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

    private Teacher findTeacherOrThrow(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new TeacherNotFoundException(id));
    }

    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
    }

    @Transactional
    public CourseResponseDto create(CourseCreateDto dto) {

        Teacher teacher = findTeacherOrThrow(dto.teacherId());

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
        return courseMapper.toResponse(findCourseOrThrow(id));
    }

    @Transactional
    public CourseResponseDto update(Long id, CourseUpdateDto dto) {
        Course course = findCourseOrThrow(id);
        Teacher teacher = findTeacherOrThrow(dto.teacherId());
        course.setTeacher(teacher);
        courseMapper.updateEntity(dto,course);
        return courseMapper.toResponse(course);

    }

    @Transactional
    public void deleteCourse(Long id) {
       /* List<Student> students = studentRepository.findAllByGroups_Id(id);*/
        Course course = findCourseOrThrow(id);
/*
        boolean hasStudentsWithOnlyOneCourse = students.stream()
                .anyMatch(s -> s.getGroups().size() == 1);

        if (hasStudentsWithOnlyOneGroup) {
            throw new GroupDeletionException(id);
        }

        students.forEach(student -> student.getGroups().remove(group));

        studentRepository.flush();*/
        courseRepository.delete(course);
    }

}
