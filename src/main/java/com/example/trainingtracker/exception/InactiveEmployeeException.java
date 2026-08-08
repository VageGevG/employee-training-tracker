package com.example.trainingtracker.exception;

public class InactiveEmployeeException extends BusinessException {
    public InactiveEmployeeException(String employeeName) {
        super("Employee '" + employeeName + "' is inactive and cannot receive new assignments.");
    }
}
