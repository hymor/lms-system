package com.universitynj.lms.exception;

public class InvalidTimetableDatesException extends RuntimeException {
    public InvalidTimetableDatesException() {
        super("End date must be after start date");
    }
}
