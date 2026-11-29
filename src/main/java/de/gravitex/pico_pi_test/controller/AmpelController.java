package de.gravitex.pico_pi_test.controller;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.Led;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AmpelController {

    @GetMapping(value = "hello")
    public String getHello(){
        return "hello";
    }

    @GetMapping(value = "ampel")
    public Ampel getAmpel(){

        Led ledRot=new Led(4);
        Led ledGelb=new Led(5);
        Led ledGruen = new Led(6);

        Ampel ampel = new Ampel("ampel1", ledRot, ledGelb, ledGruen);
        return ampel;
    }
}
