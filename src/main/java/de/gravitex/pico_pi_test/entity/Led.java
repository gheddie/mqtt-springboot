package de.gravitex.pico_pi_test.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

public class Led {

    private int pin;

    public Led(int _pin) {
        pin=_pin;
    }

    public int getPin() {
        return pin;
    }
}
