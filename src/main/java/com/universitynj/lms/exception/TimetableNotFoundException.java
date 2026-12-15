package com.universitynj.lms.exception;

public class TimetableNotFoundException extends RuntimeException {
    public TimetableNotFoundException(Long id) {
        super("Timetable not found" + id);
    }
}
