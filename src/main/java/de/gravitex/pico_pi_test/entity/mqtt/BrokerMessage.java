package de.gravitex.pico_pi_test.entity.mqtt;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BrokerMessage {

    private String topic;

    private String message;
}
