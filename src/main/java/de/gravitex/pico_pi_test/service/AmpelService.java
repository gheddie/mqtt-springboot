package de.gravitex.pico_pi_test.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.AmpelStatusDescriptor;
import de.gravitex.pico_pi_test.entity.PinSchaltung;
import de.gravitex.pico_pi_test.entity.Topic;
import de.gravitex.pico_pi_test.exception.AmpelException;
import de.gravitex.pico_pi_test.exception.AmpelNotFoundException;
import de.gravitex.pico_pi_test.service.mqtt.MqttBrokerService;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Slf4j
@Service
public class AmpelService {

    public static final String TOPIC_AMPEL_SWITCH = "ampel/switch";

    private final Map<String, Ampel> ampeln = new ConcurrentHashMap<>();

    private final TaskScheduler taskScheduler;

    private ScheduledFuture<?> scheduledTask;

    @Autowired
    MqttBrokerService brokerService;

    @Getter
    private String currentCron = "*/10 * * * * *";

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${mqtt.topics}")
    private List<String> topics;

    public AmpelService(TaskScheduler taskScheduler) {
        this.taskScheduler = taskScheduler;
    }

    @PostConstruct
    public void initScheduler() {
        updateCron(currentCron);
    }

    public synchronized void updateCron(String newCron) {
        if (newCron == null || newCron.isBlank()) {
            throw new AmpelException("Cron-Ausdruck darf nicht leer sein!");
        }
        try {
            CronTrigger trigger = new CronTrigger(newCron.trim());
            if (scheduledTask != null) {
                scheduledTask.cancel(false);
            }
            scheduledTask = taskScheduler.schedule(this::switchAmpeln, trigger);
            this.currentCron = newCron.trim();
            log.info("Neuer Cron-Takt gesetzt: '{}'", this.currentCron);
        } catch (IllegalArgumentException e) {
            throw new AmpelException("Ungültiger Cron-Ausdruck: " + newCron);
        }
    }

    public synchronized void stopScheduler() {
        if (scheduledTask != null) {
            scheduledTask.cancel(false);
            scheduledTask = null;
            this.currentCron = "PAUSIERT";
            log.info("Automatischer Ampel-Takt wurde pausiert.");
        }
    }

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
                .filter(Ampel::isOk)
                .flatMap(ampel -> ampel.getPinSchaltungen().stream())
                .sorted(Comparator.comparingInt(PinSchaltung::pin))
                .toList();
    }

    public synchronized void switchAmpeln() {
        if (ampeln.isEmpty()) {
            return;
        }
        log.info("Schalte {} registrierte Ampel(n) weiter...", ampeln.size());
        for (Ampel ampel : ampeln.values()) {
            ampel.switchStatus();
            publishAmpelState(ampel);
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

    public synchronized void switchAmpel(String identifier) {
        Ampel ampel = getAmpelById(identifier);
        ampel.switchStatus();
        publishAmpelState(ampel);
        log.info("Ampel '{}' einzeln weitergeschaltet auf: {}", identifier, ampel.toStatusString());
    }

    @Scheduled(cron = "*/10 * * * * *")
    private synchronized void publishPins() {

        log.info("publishing pins...");

        List<PinSchaltung> schaltungen = getPinSchaltungen();
        if (schaltungen.isEmpty()) {
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(schaltungen);
            brokerService.sendToBroker("ampeln/pins", json);
            log.debug("Pins gepublished ({} Einträge) auf '{}'", schaltungen.size(), "ampeln/pins");
        } catch (JsonProcessingException e) {
            log.error("Fehler beim Serialisieren der PinSchaltungen als JSON", e);
        }
    }

    private void publishAmpelState(Ampel ampel) {
        if (!ampel.isOk()) {
            log.warn("Status der defekten Ampel {"+ampel.getIdentifier()+"} wird nicht gepublished!!!");
            return;
        }
        try {
            // Hinweis: Falls dein Status-Getter anders heißt (z.B. getStatus().name()), hier anpassen
            AmpelMqttPayload payload = new AmpelMqttPayload(
                    ampel.getIdentifier(),
                    ampel.toStatusString(),
                    ampel.getPinSchaltungen()
            );
            String json = objectMapper.writeValueAsString(payload);
            brokerService.sendToBroker(TOPIC_AMPEL_SWITCH, json);
        } catch (JsonProcessingException e) {
            log.error("Fehler beim Serialisieren der Ampel '{}' als JSON", ampel.getIdentifier(), e);
        }
    }

    public List<Topic> getTopics() {
        List<Topic> result = new ArrayList<>();
        for (String topic : topics) {
            result.add(new Topic(topic));
        }
        return result;
    }

    public Ampel updateAmpel(Ampel ampel) {
        return ampeln.put(ampel.getIdentifier(), ampel);
    }

    public void mqttMessageReceived(String topic, String message) {

        // Dreckig
        Ampel ampel = ampeln.get(message);

        if (ampel == null) {
            return;
        }

        if (topic.equals("ampel/defekt")) {
            ampel.setOk(false);
        }

        if (topic.equals("ampel/ok")) {
            ampel.setOk(true);
        }
    }

    public void ampelDeaktivieren(String ampelIdentifier) {
        Ampel ampel = ampeln.get(ampelIdentifier);
        if (ampel != null) {
            ampel.setOk(false);
        }
    }
}
