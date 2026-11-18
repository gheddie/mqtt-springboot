package de.gravitex.pico_pi_test.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class AmpelException extends RuntimeException {

    public AmpelException(String message) {
        super(message);
    }
}
