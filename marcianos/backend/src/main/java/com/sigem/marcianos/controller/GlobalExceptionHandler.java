package com.sigem.marcianos.controller;

import com.sigem.marcianos.domain.exception.IntegrityRuleViolationException;
import com.sigem.marcianos.domain.exception.InvalidStateTransitionException;
import com.sigem.marcianos.domain.exception.PreconditionViolationException;
import com.sigem.marcianos.domain.exception.ResourceNotFoundException;
import com.sigem.marcianos.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PreconditionViolationException.class)
    public ResponseEntity<ApiErrorResponse> handlePreconditionViolation(
            PreconditionViolationException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Precondition Violation", ex.getMessage(), request);
    }

    @ExceptionHandler(IntegrityRuleViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleIntegrityViolation(
            IntegrityRuleViolationException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "Integrity Rule Violation", ex.getMessage(), request);
    }

    @ExceptionHandler(InvalidStateTransitionException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidStateTransition(
            InvalidStateTransitionException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, "Invalid State Transition", ex.getMessage(), request);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        return buildResponse(
                HttpStatus.CONFLICT,
                "Database Integrity Violation",
                "La operación viola una restricción de integridad en la base de datos.",
                request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadableBody(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Malformed Request",
                "El cuerpo de la petición contiene datos con formato inválido.",
                request);
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(
            HttpStatus status, String error, String message, HttpServletRequest request) {
        ApiErrorResponse body = new ApiErrorResponse(
                status.value(),
                error,
                message,
                request.getRequestURI(),
                Instant.now());
        return ResponseEntity.status(status).body(body);
    }
}
