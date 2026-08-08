package com.example.trainingtracker.exception;

public class TrainingCourseNotFoundException extends BusinessException {
    public TrainingCourseNotFoundException(Long id) {
        super("Training course with ID " + id + " not found.");
    }
}
