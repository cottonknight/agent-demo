package com.example.agentdemo.common.exception;

/**
 * Simple domain exception for predictable API errors.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
