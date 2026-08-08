package com.example.trainingtracker.exception;

public class DuplicateEmailException extends BusinessException {
    public DuplicateEmailException(String email) {
        super("Employee with email '" + email + "' already exists.");
    }
}
