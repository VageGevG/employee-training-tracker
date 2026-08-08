package com.example.trainingtracker.exception;

public class DuplicateCourseNameException extends BusinessException {
    public DuplicateCourseNameException(String name) {
        super("Training course with name '" + name + "' already exists.");
    }
}
