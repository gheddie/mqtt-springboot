package de.gravitex.pico_pi_test.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Led {

    private Integer pin;

    @Setter(AccessLevel.NONE)
    private volatile boolean on;

    public void off() {
        this.on = false;
    }

    public void on() {
        this.on = true;
    }
}