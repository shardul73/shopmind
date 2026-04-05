package com.shopmind.chat_service.exception;

import com.shopmind.chat_service.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation (MethodArgumentNotValidException e){

        String errors = e.getBindingResult().getFieldErrors()
                .stream()
                .map(a->a.getField()+": " + a.getDefaultMessage())
                .collect(Collectors.joining(","));
        log.warn("Validation failed: {}",errors);
        return build(HttpStatus.BAD_REQUEST,"Validation failed", errors);
    }

    @ExceptionHandler(ShopMindException.class)
    public ResponseEntity<ErrorResponse> handleShopMind(ShopMindException ex){
        log.error("ShopMind Error: {}",ex.getMessage());
        return build(ex.getStatus(),ex.getErrorCode(),ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unexpected error type: {}", ex.getClass().getName());
        log.error("Unexpected error: ", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR",
                "Something went wrong. Please try again.");
    }

    // single reusable method to build response
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(
                ErrorResponse.builder()
                        .status(code)
                        .message(message)
                        .timestamp(LocalDateTime.now()) // LocalDateTime not String
                        .build()
        );
    }


}