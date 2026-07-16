package com.outsera.exception;

public class DataProcessingException extends BusinessException {
    public DataProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}