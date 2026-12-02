package de.gravitex.pico_pi_test.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AmpelException extends RuntimeException {

    private final HttpStatus status;

    public AmpelException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public AmpelException(String message, HttpStatus status) {
        super(message);
        this.status = status != null ? status : HttpStatus.BAD_REQUEST;
    }
}