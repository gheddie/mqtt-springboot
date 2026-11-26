package de.gravitex.pico_pi_test.entity.mqtt;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MqttClient {

    private String clientID;
    private String address;
    private int port;

    public MqttClient(String clientID, String address, int port) {
        super();
        this.clientID = clientID;
        this.address = address;
        this.port = port;
    }
}
