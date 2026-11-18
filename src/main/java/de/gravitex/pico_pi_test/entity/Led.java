package de.gravitex.pico_pi_test.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Led {

    private int pin;

    private volatile boolean on;

    public Led(int pin) {
        this.pin = pin;
    }

    public void off() {
        this.on = false;
    }

    public void on() {
        this.on = true;
    }
}
