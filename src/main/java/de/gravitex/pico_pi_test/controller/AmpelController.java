package de.gravitex.pico_pi_test.controller;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.AmpelStatusDescriptor;
import de.gravitex.pico_pi_test.entity.PinSchaltung;
import de.gravitex.pico_pi_test.entity.Topic;
import de.gravitex.pico_pi_test.exception.AmpelException;
import de.gravitex.pico_pi_test.service.AmpelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AmpelController {

    private final AmpelService service;

    public AmpelController(AmpelService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<Ampel> registerAmpel(@RequestBody Ampel ampel) {
        Ampel registered = service.register(ampel);
        return ResponseEntity.status(HttpStatus.CREATED).body(registered);
    }

    @GetMapping("/ampeln")
    public ResponseEntity<List<Ampel>> getAllAmpeln() {
        return ResponseEntity.ok(service.getAmpeln());
    }

    @GetMapping("/ampeln/{identifier}/status")
    public ResponseEntity<AmpelStatusDescriptor> getAmpelStatus(@PathVariable String identifier) {
        return ResponseEntity.ok(service.getAmpelById(identifier).getActualState());
    }

    @GetMapping("/ampeln/{identifier}/statusstring")
    public ResponseEntity<String> getStatusString(@PathVariable String identifier) {
        return ResponseEntity.ok(service.getAmpelById(identifier).toStatusString());
    }

    @GetMapping("/pins")
    public ResponseEntity<List<PinSchaltung>> getPinSchaltungen() {
        return ResponseEntity.ok(service.getPinSchaltungen());
    }

    @GetMapping("/topics")
    public ResponseEntity<List<Topic>> getTopics() {
        return ResponseEntity.ok(service.getTopics());
    }

    @PostMapping("/switch")
    public ResponseEntity<Void> switchAmpeln() {
        service.switchAmpeln();
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/ampeln/{ampelIdentifier}")
    public ResponseEntity<Ampel> setAmpelDefect(@RequestBody Ampel ampel) {
        if (service.getAmpelById(ampel.getIdentifier()) == null) {
            throw new AmpelException("Ampel {"+ampel.getIdentifier()+"} nicht gefunden!!!");
        }
        Ampel updated = service.updateAmpel(ampel);
        return ResponseEntity.ok(updated);
    }
}