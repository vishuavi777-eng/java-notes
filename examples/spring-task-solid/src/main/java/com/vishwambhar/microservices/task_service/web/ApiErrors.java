package com.vishwambhar.microservices.task_service.web;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import com.vishwambhar.microservices.task_service.application.Models.*;

@RestControllerAdvice
public class ApiErrors {
    public record ErrorResponse(String message) {}

    @ExceptionHandler(NotFound.class)
    ResponseEntity<ErrorResponse> notFound(NotFound error) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(error.getMessage()));
    }

    @ExceptionHandler(Conflict.class)
    ResponseEntity<ErrorResponse> conflict(Conflict error) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(error.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ErrorResponse> badRequest(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(new ErrorResponse(error.getMessage()));
    }
}
