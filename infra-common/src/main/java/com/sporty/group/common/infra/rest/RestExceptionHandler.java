package com.sporty.group.common.infra.rest;

import com.sporty.group.common.exceptions.SportyBackendNotFoundException;
import com.sporty.group.common.exceptions.SportyBackendProcessingException;
import jakarta.annotation.PostConstruct;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Translates exceptions into the {@link Response} envelope ({@code successful=false} + an {@code errors}
 * map) with an appropriate HTTP status.
 *
 * <p>The {@code errors} map has a single, consistent shape: the key is the <b>offending field name</b>
 * for field-level validation failures, or the literal {@code "message"} for everything else; the value
 * is always a human-readable message.
 */
@Slf4j
@RestControllerAdvice
public class RestExceptionHandler {

    private static final String GENERAL_ERROR_KEY = "message";

    @PostConstruct
    public void init() {
        log.info("Exception handler initialized.");
    }

    /** Bean-validation failures on a {@code @Valid @RequestBody} → one entry per rejected field. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> handleInvalidBody(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ex.getBindingResult().getGlobalErrors()
                .forEach(error -> errors.putIfAbsent(error.getObjectName(), error.getDefaultMessage()));
        log.warn("Request validation failed: {}", errors);
        return failure(errors);
    }

    /** Constraint violations on {@code @Validated} method parameters (path/query) → one entry per field. */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getConstraintViolations()
                .forEach(violation -> errors.putIfAbsent(violation.getPropertyPath().toString(), violation.getMessage()));
        log.warn("Constraint violation: {}", errors);
        return failure(errors);
    }

    /** Unreadable/malformed body (bad JSON, or an unrecognized polymorphic config {@code type}). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> handleUnreadableBody(HttpMessageNotReadableException ex) {
        log.warn("Unreadable request body: {}", ex.getMessage());
        return message("Malformed or unreadable request body");
    }

    /** Invalid domain arguments surfaced from a use case (e.g. a percentage outside [0, 1]). */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Response<Void> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("Invalid argument: {}", ex.getMessage());
        return message(ex.getMessage());
    }

    @ExceptionHandler(SportyBackendNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Response<Void> handleNotFound(SportyBackendNotFoundException ex) {
        log.warn("Not found: {}", ex.getMessage());
        return message(ex.getMessage());
    }

    @ExceptionHandler(SportyBackendProcessingException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Response<Void> handleProcessing(SportyBackendProcessingException ex) {
        log.error("Processing failure", ex);
        return message(ex.getMessage());
    }

    /** A non-field error: a single {@code "message"} entry. */
    private static Response<Void> message(String text) {
        return failure(Map.of(GENERAL_ERROR_KEY, text != null ? text : "Unexpected error"));
    }

    private static Response<Void> failure(Map<String, String> errors) {
        Response<Void> response = new Response<>();
        response.setSuccessful(false);
        response.setErrors(errors);
        return response;
    }
}
