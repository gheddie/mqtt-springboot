package de.gravitex.pico_pi_test.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;

@NoArgsConstructor
@Getter
@Setter
public class Ampel {

    private String bezeichnung;

    private Led rot;

    private Led gelb;

    private Led gruen;

    private AmpelStatus ampelStatus = AmpelStatus.GO;

    public Ampel(String bezeichnung, Led rot, Led gelb, Led gruen) {
        this.bezeichnung = bezeichnung;
        this.rot = rot;
        this.gelb = gelb;
        this.gruen = gruen;
        this.ampelStatus = AmpelStatus.GO;
        applyStatus();
    }

    public void validateAndInit() {
        if (bezeichnung == null || bezeichnung.isBlank()) {
            throw new IllegalArgumentException("Bezeichnung der Ampel darf nicht leer sein.");
        }
        Objects.requireNonNull(rot, "Rote LED darf nicht null sein.");
        Objects.requireNonNull(gelb, "Gelbe LED darf nicht null sein.");
        Objects.requireNonNull(gruen, "Gruene LED darf nicht null sein.");
        if (this.ampelStatus == null) {
            this.ampelStatus = AmpelStatus.GO;
        }
        applyStatus();
    }

    private void applyStatus() {
        switch (ampelStatus) {
            case GO -> {
                rot.setOn(false);
                gelb.setOn(false);
                gruen.setOn(true);
            }
            case WARN -> {
                rot.setOn(false);
                gelb.setOn(true);
                gruen.setOn(false);
            }
            case STOP -> {
                rot.setOn(true);
                gelb.setOn(false);
                gruen.setOn(false);
            }
            case PREPARE -> {
                rot.setOn(true);
                gelb.setOn(true);
                gruen.setOn(false);
            }
        }
    }

    public String getCode() {
        return "R" + (rot.isOn() ? "1" : "0") +
                "Y" + (gelb.isOn() ? "1" : "0") +
                "G" + (gruen.isOn() ? "1" : "0");
    }

    public void switchState() {
        ampelStatus = getNextStatus();
        applyStatus();
    }

    private AmpelStatus getNextStatus() {
        return switch (ampelStatus) {
            case GO -> AmpelStatus.WARN;
            case WARN -> AmpelStatus.STOP;
            case STOP -> AmpelStatus.PREPARE;
            case PREPARE -> AmpelStatus.GO;
        };
    }
}