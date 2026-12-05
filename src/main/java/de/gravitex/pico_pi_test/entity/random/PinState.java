package de.gravitex.pico_pi_test.entity.random;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PinState {

    private int pin;
    private PinStatus pinStatus;
}
