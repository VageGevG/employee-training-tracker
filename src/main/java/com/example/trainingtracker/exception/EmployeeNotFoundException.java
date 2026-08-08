package com.example.trainingtracker.exception;

public class EmployeeNotFoundException extends BusinessException {
    public EmployeeNotFoundException(Long id) {
        super("Employee with ID " + id + " not found.");
    }
}
