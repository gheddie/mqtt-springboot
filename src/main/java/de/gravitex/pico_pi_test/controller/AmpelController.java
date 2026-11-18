package de.gravitex.pico_pi_test.controller;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.AmpelStatus;
import de.gravitex.pico_pi_test.entity.AmpelStatusDescriptor;
import de.gravitex.pico_pi_test.entity.PinSchaltung;
import de.gravitex.pico_pi_test.exception.AmpelException;
import de.gravitex.pico_pi_test.factory.AmpelStatusFactory;
import de.gravitex.pico_pi_test.service.AmpelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AmpelController {

    @Autowired
    AmpelService service;

    @GetMapping("/ampelstatus")
    public ResponseEntity<AmpelStatus> getAmpelStatus() {
        return new ResponseEntity<AmpelStatus>(AmpelStatusFactory.prepare(), HttpStatus.OK);
    }

    @GetMapping("/statusstring")
    public ResponseEntity<String> getStatusString() {
        return new ResponseEntity<String>(AmpelStatusFactory.prepare().toString(), HttpStatus.OK);
    }

    @PostMapping("/register")
    public ResponseEntity<Ampel> registerAmpel(@RequestBody Ampel ampel) throws AmpelException {
        service.register(ampel.applyState(AmpelStatusDescriptor.GO));
        return new ResponseEntity<>(ampel, HttpStatus.CREATED);
    }

    @GetMapping("/ampeln")
    public ResponseEntity<List<Ampel>> getAllAmpeln() {
        return new ResponseEntity<>(service.getAmpeln(), HttpStatus.OK);
    }

    @GetMapping("/pins")
    public ResponseEntity<List<PinSchaltung>> getPinSchaltungen() throws AmpelException {
        return new ResponseEntity<>(service.getPinSchaltungen(), HttpStatus.OK);
    }

    @Scheduled(cron = "*/10 * * * * *")
    @PostMapping("/switch")
    public ResponseEntity<Void> switchAmpeln() {
        System.out.println("...switch...");
        service.switchAmpeln();
        return ResponseEntity.ok().build();
    }
}