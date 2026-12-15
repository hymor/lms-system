package com.universitynj.lms.service;

import com.universitynj.lms.dto.timetable.TimetableCreateDto;
import com.universitynj.lms.dto.timetable.TimetableResponseDto;
import com.universitynj.lms.dto.timetable.TimetableUpdateDto;
import com.universitynj.lms.entity.Course;
import com.universitynj.lms.entity.Group;

import com.universitynj.lms.entity.Timetable;
import com.universitynj.lms.exception.*;
import com.universitynj.lms.mapper.TimetableMapper;
import com.universitynj.lms.repository.CourseRepository;
import com.universitynj.lms.repository.GroupRepository;
import com.universitynj.lms.repository.TimetableRepository;
import com.universitynj.lms.specification.TimetableSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class TimetableService {

    private final TimetableRepository timetableRepository;
    private final TimetableMapper timetableMapper;
    private final GroupRepository groupRepository;
    private final CourseRepository courseRepository;

    private Timetable findTimetableOrThrow(Long id) {
        return timetableRepository.findById(id)
                .orElseThrow(() -> new TimetableNotFoundException(id));
    }

    private Group findGroupOrThrow(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new GroupNotFoundException(id));
    }   private void validateDates(
            OffsetDateTime startDate,
            OffsetDateTime endDate
    ) {
        if (!endDate.isAfter(startDate)) {
            throw new InvalidTimetableDatesException();
        }
    }

    private void validateGroupCourse(Group group, Course course) {

        boolean assigned = group.getCourses()
                .stream()
                .anyMatch(c -> c.getId().equals(course.getId()));

        if (!assigned) {
            throw new CourseNotAssignedException(
                    group.getId(),
                    course.getId()
            );
        }
    }
    private Course findCourseOrThrow(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
    }

    @Transactional
    public TimetableResponseDto create(TimetableCreateDto dto) {

        validateDates(dto.startDate(), dto.endDate());

        Group group = findGroupOrThrow(dto.groupId());

        Course course = findCourseOrThrow(dto.courseId());

        validateGroupCourse(group, course);

        Timetable timetable = timetableMapper.toEntity(dto);

        timetable.setGroup(group);
        timetable.setCourse(course);
        timetable.setTeacher(course.getTeacher());

        Timetable savedTimetable = timetableRepository.save(timetable);

        return timetableMapper.toResponse(savedTimetable);
    }
    @Transactional(readOnly = true)
    public TimetableResponseDto getTimetableById(Long id) {
        return timetableMapper.toResponse(
                findTimetableOrThrow(id)
        );
    }

    @Transactional
    public void deleteTimetable(Long id) {
        Timetable timetable = findTimetableOrThrow(id);
        timetableRepository.delete(timetable);
    }

    @Transactional
    public TimetableResponseDto update(
            Long id,
            TimetableUpdateDto dto
    ) {
        Timetable timetable = findTimetableOrThrow(id);

        validateDates(dto.startDate(), dto.endDate());

        Group group = findGroupOrThrow(dto.groupId());
        Course course = findCourseOrThrow(dto.courseId());

        validateGroupCourse(group, course);

        timetableMapper.updateEntity(dto, timetable);

        timetable.setGroup(group);
        timetable.setCourse(course);
        timetable.setTeacher(course.getTeacher());

        return timetableMapper.toResponse(timetable);
    }

    @Transactional(readOnly = true)
    public Page<TimetableResponseDto> getAllTimetables(
            Long groupId,
            Long teacherId,
            Long courseId,
            OffsetDateTime from,
            OffsetDateTime to,
            Pageable pageable
    ) {
        if (from != null && to != null) {
            validateDates(from, to);
        }

        Specification<Timetable> spec =
                Specification.unrestricted();

        if (groupId != null) {
            spec = spec.and(
                    TimetableSpecification.hasGroupId(groupId)
            );
        }

        if (teacherId != null) {
            spec = spec.and(
                    TimetableSpecification.hasTeacherId(teacherId)
            );
        }

        if (courseId != null) {
            spec = spec.and(
                    TimetableSpecification.hasCourseId(courseId)
            );
        }

        if (from != null) {
            spec = spec.and(
                    TimetableSpecification.endsAfter(from)
            );
        }

        if (to != null) {
            spec = spec.and(
                    TimetableSpecification.startsBefore(to)
            );
        }

        return timetableRepository.findAll(spec, pageable)
                .map(timetableMapper::toResponse);
    }
}
