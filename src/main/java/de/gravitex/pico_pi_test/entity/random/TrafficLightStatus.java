package de.gravitex.pico_pi_test.entity.random;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class TrafficLightStatus {

    private String identifier;

    private String status;

    private List<PinState> pins;
}