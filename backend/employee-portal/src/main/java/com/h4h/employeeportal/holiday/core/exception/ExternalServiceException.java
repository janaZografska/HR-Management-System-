package com.h4h.employeeportal.holiday.core.exception;

public class ExternalServiceException extends RuntimeException{

    public ExternalServiceException(String message,Throwable cause) {
        super(message, cause);
    }
}
