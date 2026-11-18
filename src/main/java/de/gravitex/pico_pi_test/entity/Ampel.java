package de.gravitex.pico_pi_test.entity;

import de.gravitex.pico_pi_test.exception.AmpelException;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Ampel {

    private String identifier;

    private Led green;

    private Led yellow;

    private Led red;

    private AmpelStatusDescriptor actualState;

    public Ampel applyState(AmpelStatusDescriptor descriptor) {
        off();
        switch (descriptor) {
            case GO:
                green.on();
                break;
            case WARN:
                yellow.on();
                break;
            case STOP:
                red.on();
                break;
            case PREPARE:
                yellow.on();
                red.on();
                break;
        }
        actualState = descriptor;
        return this;
    }

    private void off() {
        green.off();
        yellow.off();
        red.off();
    }

    public void checkPins(Ampel ampel) throws AmpelException {
        if (!getPins().retainAll(ampel.getPins()))
        {
            throw new AmpelException("Doppelte PINs in Ampel {"+ampel.getIdentifier()+"}!!!");
        }
    }

    private List<Integer> getPins() {
        List<Integer> pins = new ArrayList<>();
        pins.add(green.getPin());
        pins.add(yellow.getPin());
        pins.add(red.getPin());
        return pins;
    }

    public void switchStatus() {
        applyState(getFollowUpState());
    }

    private AmpelStatusDescriptor getFollowUpState() {
        switch(actualState) {
            case GO:
                return AmpelStatusDescriptor.WARN;
            case WARN:
                return AmpelStatusDescriptor.STOP;
            case STOP:
                return AmpelStatusDescriptor.PREPARE;
            case PREPARE:
                return AmpelStatusDescriptor.GO;
            default:
                return null;
        }
    }
}