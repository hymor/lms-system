package com.universitynj.lms.specification;

import com.universitynj.lms.entity.Timetable;
import org.springframework.data.jpa.domain.Specification;

import java.time.OffsetDateTime;

    public final class TimetableSpecification {

        private TimetableSpecification() {
        }

        public static Specification<Timetable> hasGroupId(Long groupId) {
            return (root, query, cb) ->
                    cb.equal(root.get("group").get("id"), groupId);
        }

        public static Specification<Timetable> hasTeacherId(Long teacherId) {
            return (root, query, cb) ->
                    cb.equal(root.get("teacher").get("id"), teacherId);
        }

        public static Specification<Timetable> hasCourseId(Long courseId) {
            return (root, query, cb) ->
                    cb.equal(root.get("course").get("id"), courseId);
        }

        public static Specification<Timetable> endsAfter(OffsetDateTime from) {
            return (root, query, cb) ->
                    cb.greaterThan(root.get("endDate"), from);
        }

        public static Specification<Timetable> startsBefore(OffsetDateTime to) {
            return (root, query, cb) ->
                    cb.lessThan(root.get("startDate"), to);
        }
    }

