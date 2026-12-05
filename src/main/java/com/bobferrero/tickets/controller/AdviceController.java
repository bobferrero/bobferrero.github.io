package com.bobferrero.tickets.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice
public class AdviceController {

    @ExceptionHandler(exception = Throwable.class)
    public ResponseEntity<Map<String, Object>> throwable(Throwable throwable) {
        return ResponseEntity.internalServerError()
                .body(Map.of("error", extractMessageNullSafe(throwable), "status", HttpStatus.INTERNAL_SERVER_ERROR.value()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> responseStatusException(ResponseStatusException ex) {
        String reason = ex.getReason() != null ? ex.getReason() : "unknown.error";
        return ResponseEntity.status(ex.getStatusCode())
                .body(Map.of("error", reason, "status", ex.getStatusCode().value()));
    }

    @ExceptionHandler(exception = Exception.class)
    public ResponseEntity<Map<String, Object>> exception(Exception exception) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", extractMessageNullSafe(exception), "status", HttpStatus.BAD_REQUEST.value()));
    }

    private static String extractMessageNullSafe(Throwable throwable) {
        return throwable.getMessage() != null ? throwable.getMessage() : throwable.getClass().getSimpleName();
    }
}
