package com.example.trainingtracker.exception;

public class DuplicateTrainingAssignmentException extends BusinessException {
    public DuplicateTrainingAssignmentException(String employeeName, String courseName) {
        super("Employee '" + employeeName + "' is already assigned to course '" + courseName + "'.");
    }
}
