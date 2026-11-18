package de.gravitex.pico_pi_test.entity;

import de.gravitex.pico_pi_test.exception.AmpelException;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class Ampel {

    private String identifier;

    private Led green;

    private Led yellow;

    private Led red;

    private AmpelStatusDescriptor actualState;

    public synchronized Ampel applyState(AmpelStatusDescriptor descriptor) {
        if (descriptor == null) {
            throw new AmpelException("AmpelStatusDescriptor darf nicht null sein!");
        }
        off();
        switch (descriptor) {
            case GO -> green.on();
            case WARN -> yellow.on();
            case STOP -> red.on();
            case PREPARE -> {
                yellow.on();
                red.on();
            }
        }
        this.actualState = descriptor;
        return this;
    }

    private void off() {
        green.off();
        yellow.off();
        red.off();
    }

    public void validateInternalPins() {
        if (identifier == null || identifier.isBlank()) {
            throw new AmpelException("Ampel-Identifier darf nicht leer sein!");
        }
        if (green == null || yellow == null || red == null) {
            throw new AmpelException("Alle drei LEDs (green, yellow, red) müssen definiert sein!");
        }
        List<Integer> pins = getPins();
        Set<Integer> uniquePins = new HashSet<>(pins);
        if (uniquePins.size() != pins.size()) {
            throw new AmpelException("Doppelte PINs innerhalb von Ampel {" + identifier + "}!");
        }
    }

    public void checkPinConflictsWith(Ampel other) {
        if (!Collections.disjoint(this.getPins(), other.getPins())) {
            throw new AmpelException(
                    "PIN-Konflikt zwischen Ampel {" + this.identifier + "} und Ampel {" + other.getIdentifier() + "}!"
            );
        }
    }

    public List<Integer> getPins() {
        return List.of(green.getPin(), yellow.getPin(), red.getPin());
    }

    public synchronized List<PinSchaltung> getPinSchaltungen() {
        return List.of(
                new PinSchaltung(green.getPin(), green.isOn() ? PinStatus.HIGH : PinStatus.LOW),
                new PinSchaltung(yellow.getPin(), yellow.isOn() ? PinStatus.HIGH : PinStatus.LOW),
                new PinSchaltung(red.getPin(), red.isOn() ? PinStatus.HIGH : PinStatus.LOW)
        );
    }

    public synchronized void switchStatus() {
        if (actualState == null) {
            applyState(AmpelStatusDescriptor.STOP);
            return;
        }
        applyState(getFollowUpState());
    }

    private AmpelStatusDescriptor getFollowUpState() {
        return switch (actualState) {
            case GO -> AmpelStatusDescriptor.WARN;
            case WARN -> AmpelStatusDescriptor.STOP;
            case STOP -> AmpelStatusDescriptor.PREPARE;
            case PREPARE -> AmpelStatusDescriptor.GO;
        };
    }

    public synchronized String toStatusString() {
        return "R" + (red.isOn() ? 1 : 0)
                + "Y" + (yellow.isOn() ? 1 : 0)
                + "G" + (green.isOn() ? 1 : 0);
    }
}
