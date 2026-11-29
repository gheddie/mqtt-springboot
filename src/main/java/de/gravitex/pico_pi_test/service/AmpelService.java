package de.gravitex.pico_pi_test.service;

import de.gravitex.pico_pi_test.entity.Ampel;
import org.springframework.stereotype.Service;

@Service
public class AmpelService {

    private Ampel ampel;

    public void setAmpel(Ampel ampel) {
        this.ampel = ampel;
    }
}