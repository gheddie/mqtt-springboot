package de.gravitex.pico_pi_test.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.random.PinState;
import de.gravitex.pico_pi_test.entity.random.PinStatus;
import de.gravitex.pico_pi_test.entity.random.TrafficLightStatus;
import de.gravitex.pico_pi_test.exception.AmpelException;
import de.gravitex.pico_pi_test.service.mqtt.MqttBrokerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class AmpelService {

    private static final String TOPIC_AMPEL_SWITCH = "ampel/switch";

    @Autowired
    ObjectMapper objectMapper;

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

    @Scheduled(cron = "*/2 * * * * *")
    public void test() {

        boolean red = randomize();
        boolean yellow = randomize();
        boolean green = randomize();

        System.out.println("red:"+red+"|yellow:"+yellow+"|green:"+green);

        sendAmpelMessage(red, yellow, green);
    }

    private void sendAmpelMessage(boolean red, boolean yellow, boolean green) {

        PinState pRed = new PinState(4, red ? PinStatus.HIGH : PinStatus.LOW);
        PinState pYellow = new PinState(5, yellow ? PinStatus.HIGH : PinStatus.LOW);
        PinState pGreen = new PinState(6, green ? PinStatus.HIGH : PinStatus.LOW);

        TrafficLightStatus status = new TrafficLightStatus("Werner", "R1Y1G1", List.of(pRed, pYellow, pGreen));

        try {
            String json = objectMapper.writeValueAsString(status);
            log.info(json);
            brokerService.sendToBroker(TOPIC_AMPEL_SWITCH, json);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    public boolean randomize() {
        return ThreadLocalRandom.current().nextBoolean();
    }
}