package com.example.trainingtracker.exception;

/**
 * Base class for all business-logic exceptions.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
