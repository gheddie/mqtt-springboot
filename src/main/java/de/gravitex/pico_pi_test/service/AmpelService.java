package de.gravitex.pico_pi_test.service;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.Led;
import de.gravitex.pico_pi_test.entity.PinSchaltung;
import de.gravitex.pico_pi_test.entity.PinStatus;
import de.gravitex.pico_pi_test.exception.AmpelException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AmpelService {

    private final Map<String, Ampel> ampeln = new ConcurrentHashMap<>();

    public void register(Ampel ampel) throws AmpelException {
        if (ampeln.get(ampel.getIdentifier()) != null) {
            throw new AmpelException("Ampel {"+ampel.getIdentifier()+"} bereits registriert!");
        }
        checkPins(ampel);
        System.out.println("registered in service --> " + ampel.getIdentifier());
        ampeln.put(ampel.getIdentifier(), ampel);
    }

    private void checkPins(Ampel ampel) throws AmpelException {
        for (Ampel existingAmpel : ampeln.values()) {
            existingAmpel.checkPins(ampel);
        }
    }

    public List<Ampel> getAmpeln() {
        return new ArrayList<>(ampeln.values());
    }

    public List<PinSchaltung> getPinSchaltungen() throws AmpelException {

        Map<Integer, PinStatus> belegungen = new HashMap<>();
        List<PinSchaltung> result = new ArrayList<>();
        for (Ampel ampel : ampeln.values()) {
            putBelegung(ampel.getGreen(), belegungen);
            putBelegung(ampel.getYellow(), belegungen);
            putBelegung(ampel.getRed(), belegungen);
        }
        for (Integer pin : belegungen.keySet()) {
            result.add(new PinSchaltung(pin, belegungen.get(pin)));
        }
        return result;
    }

    private void putBelegung(Led led, Map<Integer, PinStatus> belegungen) throws AmpelException {

        if (belegungen.get(Integer.valueOf(led.getPin())) != null) {
            throw new AmpelException("PIN {"+led.getPin()+"} ist doppelt belegt!!!");
        }
        belegungen.put(Integer.valueOf(led.getPin()), led.isOn() ? PinStatus.HIGH : PinStatus.LOW);
    }

    public void switchAmpeln() {
        for (Ampel ampel : ampeln.values()) {
            ampel.switchStatus();
        }
    }
}
