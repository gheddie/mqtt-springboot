package de.gravitex.pico_pi_test.exception.handler;

import de.gravitex.pico_pi_test.exception.AmpelException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AmpelException.class)
    public ResponseEntity<Map<String, Object>> handleAmpelException(AmpelException ex) {
        Map<String, Object> errorBody = Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", HttpStatus.FORBIDDEN.value(),
                "error", "Ampel-Fehler",
                "message", ex.getMessage() != null ? ex.getMessage() : "Aktion nicht erlaubt"
        );
        return new ResponseEntity<>(errorBody, HttpStatus.FORBIDDEN);
    }
}