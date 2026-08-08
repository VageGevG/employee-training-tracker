package com.example.trainingtracker.exception;

public class InactiveTrainingCourseException extends BusinessException {
    public InactiveTrainingCourseException(String courseName) {
        super("Training course '" + courseName + "' is inactive and cannot be assigned.");
    }
}
