package de.gravitex.pico_pi_test.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

public class Ampel {

    public Ampel(String bezeichnung, Led rot, Led gelb, Led gruen) {
        this.bezeichnung = bezeichnung;
        this.rot = rot;
        this.gelb = gelb;
        this.gruen = gruen;
    }

    private String bezeichnung;

    private Led rot;

    private Led gelb;

    private Led gruen;

    public String getBezeichnung() {
        return bezeichnung;
    }

    public Led getRot() {
        return rot;
    }

    public Led getGelb() {
        return gelb;
    }

    public Led getGruen() {
        return gruen;
    }
}
