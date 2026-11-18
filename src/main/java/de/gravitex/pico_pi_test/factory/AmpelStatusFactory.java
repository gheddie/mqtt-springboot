package de.gravitex.pico_pi_test.factory;

import de.gravitex.pico_pi_test.entity.AmpelStatus;

public class AmpelStatusFactory {

    public static AmpelStatus go() {
        return AmpelStatus.from(0,0,1);
    }

    public static AmpelStatus warn() {
        return AmpelStatus.from(0,1,0);
    }

    public static AmpelStatus stop() {
        return AmpelStatus.from(1,0,0);
    }

    public static AmpelStatus prepare() {
        return AmpelStatus.from(1,1,0);
    }
}