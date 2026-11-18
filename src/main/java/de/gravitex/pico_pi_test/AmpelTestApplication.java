package de.gravitex.pico_pi_test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AmpelTestApplication {

	public static void main(String[] args) {
		SpringApplication.run(AmpelTestApplication.class, args);
	}
}
