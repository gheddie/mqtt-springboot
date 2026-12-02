package de.gravitex.pico_pi_test.service;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.exception.AmpelException;
import de.gravitex.pico_pi_test.service.mqtt.MqttBrokerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class AmpelService {

    @Value("${mqtt.topic.switchstate:ampel/switchstate}")
    private String topicSwitchState;

    private final MqttBrokerService brokerService;

    private final AtomicReference<Ampel> ampelRef = new AtomicReference<>();

    public synchronized void registerAmpel(Ampel ampel) {
        if (ampel == null) {
            throw new AmpelException("Ampel-Daten fehlen.", HttpStatus.BAD_REQUEST);
        }
        if (ampelRef.get() != null) {
            throw new AmpelException("Ampel wurde bereits registriert!", HttpStatus.CONFLICT);
        }
        try {
            ampel.validateAndInit();
        } catch (RuntimeException e) {
            throw new AmpelException("Ungueltige Ampel-Konfiguration: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }

        ampelRef.set(ampel);
        log.info("Ampel registriert: {}", ampel.getBezeichnung());
        postAmpelStatus(ampel);
    }

    public Ampel getAmpel() {
        Ampel current = ampelRef.get();
        if (current == null) {
            throw new AmpelException("Keine Ampel registriert!", HttpStatus.NOT_FOUND);
        }
        return current;
    }

    public synchronized void unregisterAmpel() {
        if (ampelRef.getAndSet(null) == null) {
            throw new AmpelException("Keine Ampel zum Abmelden vorhanden.", HttpStatus.NOT_FOUND);
        }
        log.info("Ampel erfolgreich abgemeldet.");
    }

    @Scheduled(cron = "*/2 * * * * *")
    public synchronized void switchAmpel() {
        Ampel current = ampelRef.get();
        if (current == null) {
            log.debug("Es wurde noch keine Ampel registriert...");
            return;
        }

        current.switchState();
        postAmpelStatus(current);
    }

    private void postAmpelStatus(Ampel ampel) {
        String ampelCode = ampel.getCode();
        log.info("Sende Status fuer Ampel '{}': {}", ampel.getBezeichnung(), ampelCode);
        brokerService.sendToBroker(topicSwitchState, ampelCode);
    }
}