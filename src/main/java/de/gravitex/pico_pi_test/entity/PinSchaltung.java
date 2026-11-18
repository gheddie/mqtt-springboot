package de.gravitex.pico_pi_test.entity;

import lombok.Getter;

@Getter
public class PinSchaltung {

    private int pin;

    private PinStatus pinStatus;

    public PinSchaltung(int pin, PinStatus pinStatus) {
        this.pin = pin;
        this.pinStatus = pinStatus;
    }
}