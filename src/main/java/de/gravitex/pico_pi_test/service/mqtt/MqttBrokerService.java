package de.gravitex.pico_pi_test.service.mqtt;

import de.gravitex.pico_pi_test.entity.mqtt.BrokerStatus;
import de.gravitex.pico_pi_test.entity.mqtt.MqttClient;
import de.gravitex.pico_pi_test.service.AmpelService;
import io.moquette.BrokerConstants;
import io.moquette.broker.ClientDescriptor;
import io.moquette.broker.Server;
import io.moquette.broker.config.MemoryConfig;
import io.moquette.interception.AbstractInterceptHandler;
import io.moquette.interception.InterceptHandler;
import io.moquette.interception.messages.InterceptConnectMessage;
import io.moquette.interception.messages.InterceptDisconnectMessage;
import io.moquette.interception.messages.InterceptPublishMessage;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.mqtt.MqttMessageBuilders;
import io.netty.handler.codec.mqtt.MqttQoS;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MqttBrokerService {

    // Auch an Clients senden, die später dazugekommen sind?
    public static final boolean SEND_TO_RETAINED = true;

    @Value("${mqtt.broker.host}")
    private String host;

    @Value("${mqtt.broker.port}")
    private String port;

    private Server mqttServer;

    @Autowired
    MqttReceiverService mqttReceiverService;

    @PostConstruct
    public void startBroker() throws IOException {
        mqttServer = new Server();

        Properties props = new Properties();
        props.setProperty(BrokerConstants.HOST_PROPERTY_NAME, host); // 0.0.0.0 = erreichbar im WLAN
        props.setProperty(BrokerConstants.PORT_PROPERTY_NAME, port); // 1883
        props.setProperty(BrokerConstants.ALLOW_ANONYMOUS_PROPERTY_NAME, "true");

        List<InterceptHandler> handlers = Collections.singletonList(new AbstractInterceptHandler() {
            @Override
            public String getID() {
                return "SpringBootBrokerListener";
            }

            @Override
            public void onConnect(InterceptConnectMessage msg) {
                log.info(">>> Arduino verbunden! Client-ID: ", msg.getClientID());
            }

            @Override
            public void onDisconnect(InterceptDisconnectMessage msg) {
                log.info(">>> Arduino getrennt! Client-ID: ", msg.getClientID());
            }

            @Override
            public void onPublish(InterceptPublishMessage msg) {
                String topic = msg.getTopicName();
                String payload = new String(ByteBufUtil.getBytes(msg.getPayload()), StandardCharsets.UTF_8);
                log.info(">>> Nachricht vom Arduino | Topic: " + topic + " | Wert: " + payload);

                // Hier deine eigene Logik einbauen (z. B. in Datenbank speichern oder reagieren)
                mqttReceiverService.messageReceived(topic, payload);
            }

            @Override
            public void onSessionLoopError(Throwable error) {

            }
        });

        mqttServer.startServer(new MemoryConfig(props), handlers);
        log.info("=== Eingebetteter MQTT-Broker gestartet auf " + host + ":" + port + " ===");
    }

    // Sendet einen Befehl vom Backend an alle abonnierten Arduinos
    public void sendToBroker(String topic, String message) {

        var mqttMessage = MqttMessageBuilders.publish()
                .topicName(topic)
                .retained(SEND_TO_RETAINED)
                .qos(MqttQoS.AT_LEAST_ONCE)
                .payload(Unpooled.copiedBuffer(message, StandardCharsets.UTF_8))
                .build();

        mqttServer.internalPublish(mqttMessage, "SpringBootBackend");
        log.info("<<< Befehl gesendet | Topic: " + topic + " | Inhalt: " + message);
    }

    @PreDestroy
    public void stopBroker() {
        if (mqttServer != null) {
            mqttServer.stopServer();
            log.info("=== Eingebetteter MQTT-Broker gestoppt ===");
        }
    }

    public BrokerStatus getStatus() {
        if (mqttServer == null) {
            return new BrokerStatus(false, host, port, 0, Collections.emptySet());
        }

        var clients = mqttServer.listConnectedClients();
        Set<String> clientIds = (clients == null)
                ? Collections.emptySet()
                : clients.stream()
                .map(ClientDescriptor::getClientID)
                .collect(Collectors.toSet());

        return new BrokerStatus(
                true,
                host,
                port,
                clientIds.size(),
                clientIds
        );
    }

    public List<MqttClient> getClients() {
        if (mqttServer == null) {
            return Collections.emptyList();
        }

        var clients = mqttServer.listConnectedClients();
        if (clients == null || clients.isEmpty()) {
            return Collections.emptyList();
        }

        return clients.stream()
                .map(client -> new MqttClient(
                        client.getClientID(),
                        client.getAddress(),
                        client.getPort()
                ))
                .collect(Collectors.toList());
    }
}