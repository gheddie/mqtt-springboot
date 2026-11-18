package de.gravitex.pico_pi_test.entity;

import lombok.Getter;

@Getter
public class Led {

    int pin;

    boolean on;

    public Led(int pin) {
        this.pin = pin;
    }

    public void off() {
        on = false;
    }

    public void on() {
        on = true;
    }
}