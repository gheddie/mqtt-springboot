package de.gravitex.pico_pi_test.entity;

import lombok.Getter;

@Getter
public class AmpelStatus {

    private boolean red;
    private boolean yellow;
    private boolean green;

    private AmpelStatus(boolean red, boolean yellow, boolean green) {
        this.red = red;
        this.yellow = yellow;
        this.green = green;
    }

    public static AmpelStatus from(boolean _red, boolean _yellow, boolean _green) {
        return new AmpelStatus(_red, _yellow, _green);
    }

    public static AmpelStatus from(int _red, int _yellow, int _green) {
        return from(_red != 0, _yellow != 0, _green != 0);
    }

    @Override
    public String toString() {
        return "R" + (red?1:0) + "Y" + (yellow?1:0) + "G" + (green?1:0);
    }
}