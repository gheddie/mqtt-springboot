package de.gravitex.pico_pi_test.service;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.AmpelStatusDescriptor;
import de.gravitex.pico_pi_test.entity.PinSchaltung;
import de.gravitex.pico_pi_test.exception.AmpelException;
import de.gravitex.pico_pi_test.exception.AmpelNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class AmpelService {

    private final Map<String, Ampel> ampeln = new ConcurrentHashMap<>();

    public synchronized Ampel register(Ampel ampel) {
        if (ampel == null) {
            throw new AmpelException("Ampel-Objekt darf nicht null sein!");
        }
        ampel.validateInternalPins();

        if (ampeln.containsKey(ampel.getIdentifier())) {
            throw new AmpelException("Ampel {" + ampel.getIdentifier() + "} ist bereits registriert!");
        }

        for (Ampel existingAmpel : ampeln.values()) {
            existingAmpel.checkPinConflictsWith(ampel);
        }

        ampel.applyState(AmpelStatusDescriptor.GO);
        ampeln.put(ampel.getIdentifier(), ampel);
        log.info("Ampel '{}' erfolgreich registriert (Pins: {}).", ampel.getIdentifier(), ampel.getPins());
        return ampel;
    }

    public List<Ampel> getAmpeln() {
        return new ArrayList<>(ampeln.values());
    }

    public Ampel getAmpelById(String identifier) {
        Ampel ampel = ampeln.get(identifier);
        if (ampel == null) {
            throw new AmpelNotFoundException("Ampel {" + identifier + "} wurde nicht gefunden!");
        }
        return ampel;
    }

    public List<PinSchaltung> getPinSchaltungen() {
        return ampeln.values().stream()
                .flatMap(ampel -> ampel.getPinSchaltungen().stream())
                .sorted(Comparator.comparingInt(PinSchaltung::pin))
                .toList();
    }

    @Scheduled(cron = "*/10 * * * * *")
    public synchronized void switchAmpeln() {
        if (ampeln.isEmpty()) {
            return;
        }
        log.info("Schalte {} registrierte Ampel(n) weiter...", ampeln.size());
        for (Ampel ampel : ampeln.values()) {
            ampel.switchStatus();
            log.info("Status Ampel {} : {}", ampel.getIdentifier(), ampel.toStatusString());
        }
    }

    public synchronized void deleteAmpel(String identifier) {
        Ampel removed = ampeln.remove(identifier);
        if (removed == null) {
            throw new AmpelNotFoundException("Ampel {" + identifier + "} wurde nicht gefunden!");
        }
        log.info("Ampel '{}' wurde gelöscht (Pins {} sind wieder frei).", identifier, removed.getPins());
    }

    public void switchAmpel(String identifier) {
        Ampel ampel = getAmpelById(identifier);
        ampel.switchStatus();
        log.info("Ampel '{}' einzeln weitergeschaltet auf: {}", identifier, ampel.toStatusString());
    }
}