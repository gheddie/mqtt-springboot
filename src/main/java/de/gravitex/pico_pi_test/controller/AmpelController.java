package de.gravitex.pico_pi_test.controller;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.Led;
import de.gravitex.pico_pi_test.service.AmpelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AmpelController {

    @Autowired
    AmpelService ampelService;

    @GetMapping(value = "hello")
    public String getHello(){
        return "hello";
    }

    @GetMapping(value = "ampel")
    public Ampel getAmpel(){

        Ampel ampel = new Ampel("ampel1", new Led(4), new Led(5), new Led(6));
        return ampel;
    }

    @PostMapping(value="register")
    public void registerAmpel(@RequestBody Ampel ampel){
        System.out.println("ampel registrirt:"+ampel.getBezeichnung());
        ampelService.setAmpel(ampel);
    }
}
