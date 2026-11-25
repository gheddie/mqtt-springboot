package de.gravitex.pico_pi_test.service;

import de.gravitex.pico_pi_test.entity.PinSchaltung;
import java.util.List;

public record AmpelMqttPayload(
        String identifier,
        String status,
        List<PinSchaltung> pins
) {}
