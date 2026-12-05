package com.martynakr.employee_creator.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.martynakr.employee_creator.common.dtos.ApiExceptionResponse;
import com.martynakr.employee_creator.common.exceptions.ConflictException;
import com.martynakr.employee_creator.common.exceptions.NotFoundException;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiExceptionResponse> handleNotFoundException(NotFoundException ex, HttpServletRequest req) {

        ApiExceptionResponse res = ApiExceptionResponse.of(HttpStatus.NOT_FOUND, ex.getMessage(), req.getRequestURI());
        return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiExceptionResponse> handleConflictException(ConflictException ex, HttpServletRequest req) {
        ApiExceptionResponse res = ApiExceptionResponse.of(HttpStatus.CONFLICT, ex.getMessage(), req.getRequestURI());
        return new ResponseEntity<>(res, HttpStatus.CONFLICT);
    }

    // Safety net for unique-constraint races (two requests passing the exists check at the same time)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiExceptionResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, HttpServletRequest req) {
        ApiExceptionResponse res = ApiExceptionResponse.of(HttpStatus.CONFLICT,
                "Request conflicts with existing data", req.getRequestURI());
        return new ResponseEntity<>(res, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiExceptionResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, List<String>> details = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(
                (e) -> details.computeIfAbsent(e.getField(), key -> new ArrayList<>()).add(e.getDefaultMessage()));

        ApiExceptionResponse response = ApiExceptionResponse.of(HttpStatus.BAD_REQUEST, "Dto validation failed",
                req.getRequestURI(), details);
        return ResponseEntity.badRequest().body(response);

    }

}
