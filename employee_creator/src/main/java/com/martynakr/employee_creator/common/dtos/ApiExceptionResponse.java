package com.martynakr.employee_creator.common.dtos;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;

public record ApiExceptionResponse(String path, String message, Instant timeStamp, int status,
        Map<String, List<String>> details) {
    public static ApiExceptionResponse of(HttpStatus status, String message, String path) {
        return new ApiExceptionResponse(path, message, Instant.now(), status.value(), null);

    }

    public static ApiExceptionResponse of(HttpStatus status, String message, String path,
            Map<String, List<String>> details) {
        return new ApiExceptionResponse(path, message, Instant.now(), status.value(), details);

    }
}
