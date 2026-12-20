package com.martynakr.employee_creator.common.exceptions;

public class ServiceValidationException extends RuntimeException {

    public ServiceValidationException(String message) {
        super(message);
    }
}
