package de.gravitex.pico_pi_test.service.mqtt;

import de.gravitex.pico_pi_test.service.AmpelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MqttReceiverService {

    @Autowired
    AmpelService ampelService;

    public void messageReceived(String topic, String payload) {
        log.info("messageReceived --> {"+topic+"} --> " + payload);
        ampelService.mqttMessageReceived(topic, payload);
    }
}