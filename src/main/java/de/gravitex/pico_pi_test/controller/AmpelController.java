package de.gravitex.pico_pi_test.controller;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.AmpelStatusDescriptor;
import de.gravitex.pico_pi_test.entity.PinSchaltung;
import de.gravitex.pico_pi_test.service.AmpelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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

    @Scheduled(cron = "*/10 * * * * *")
    @PostMapping("/switch")
    public ResponseEntity<Void> switchAmpeln() {
        service.switchAmpeln();
        return ResponseEntity.ok().build();
    }
}
