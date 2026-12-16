package com.universitynj.lms.exception;

public class CourseNotAssignedException extends RuntimeException {
    public CourseNotAssignedException(Long groupId, Long courseId) {
        super("Course with id " + courseId
                + " is not assigned to group with id " + groupId);
    }
}
