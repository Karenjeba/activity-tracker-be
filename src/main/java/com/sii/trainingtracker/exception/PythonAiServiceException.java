package com.sii.trainingtracker.exception;

public class PythonAiServiceException extends RuntimeException {

    public PythonAiServiceException(String message) {
        super(message);
    }

    public PythonAiServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
