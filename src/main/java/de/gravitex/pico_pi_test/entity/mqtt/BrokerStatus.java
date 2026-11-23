package de.gravitex.pico_pi_test.entity.mqtt;

import java.util.Set;

public record BrokerStatus(
        boolean running,
        String host,
        String port,
        int connectedClientsCount,
        Set<String> connectedClientIds
) {

}