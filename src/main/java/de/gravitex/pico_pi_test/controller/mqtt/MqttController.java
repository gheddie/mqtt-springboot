package de.gravitex.pico_pi_test.controller.mqtt;

import de.gravitex.pico_pi_test.entity.mqtt.BrokerMessage;
import de.gravitex.pico_pi_test.entity.mqtt.BrokerStatus;
import de.gravitex.pico_pi_test.entity.mqtt.MqttClient;
import de.gravitex.pico_pi_test.service.mqtt.MqttBrokerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/mqtt")
@RequiredArgsConstructor
public class MqttController {

    private final MqttBrokerService brokerService;

    @PostMapping("/testsendbrokermessage")
    public ResponseEntity<String> testSendMqtt(@RequestBody BrokerMessage message) {
        brokerService.sendToBroker(message.getTopic(), message.getMessage());
        return ResponseEntity.ok("Gesendet an [" + message.getTopic() + "]: " + message.getMessage());
    }

    @GetMapping("/status")
    public ResponseEntity<BrokerStatus> getBrokerStatus() {
        return ResponseEntity.ok(brokerService.getStatus());
    }

    @GetMapping("/mqttclients")
    public ResponseEntity<List<MqttClient>> getConnectedClients() {
        return ResponseEntity.ok(brokerService.getClients());
    }
}