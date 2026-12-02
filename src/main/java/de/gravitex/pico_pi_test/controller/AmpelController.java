package de.gravitex.pico_pi_test.controller;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.service.AmpelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AmpelController {

    private final AmpelService ampelService;

    @GetMapping("/ampel")
    public ResponseEntity<Ampel> getAmpel() {
        return ResponseEntity.ok(ampelService.getAmpel());
    }

    @PostMapping("/register")
    public ResponseEntity<Ampel> registerAmpel(@RequestBody Ampel ampel) {
        ampelService.registerAmpel(ampel);
        return ResponseEntity.status(HttpStatus.CREATED).body(ampel);
    }

    @DeleteMapping("/ampel")
    public ResponseEntity<Void> unregisterAmpel() {
        ampelService.unregisterAmpel();
        return ResponseEntity.noContent().build();
    }
}