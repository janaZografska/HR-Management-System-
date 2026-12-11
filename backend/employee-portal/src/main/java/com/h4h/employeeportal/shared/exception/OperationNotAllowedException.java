package com.h4h.employeeportal.shared.exception;
public class OperationNotAllowedException extends RuntimeException {

    public OperationNotAllowedException(String errorCode) {
        super(errorCode);
    }
}