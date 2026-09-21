package manager.gateway.client.dispatcher;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.GatewayClient;
import manager.gateway.client.payload.EncodedCommand;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.CommandResponse;

@Component
public class GatewayClientDispatcher {
    private final Map<Protocol, GatewayClient> clients;

    public GatewayClientDispatcher(List<GatewayClient> clientList) {
        Map<Protocol, GatewayClient> copyMap = new HashMap<>();
        for (GatewayClient client : clientList) {
            copyMap.put(client.protocol(), client);
        }
        this.clients = Map.copyOf(copyMap);
    }

    public CommandResponse exec(GatewayConnection gateway, EncodedCommand encodedCommand) {
        GatewayClient client = clients.get(gateway.protocol());
        if (client == null) {
            throw new UnsupportedConfigurationException(
                    "No gateway client for protocol: " + gateway.protocol());
        }

        return client.exec(gateway, encodedCommand);
    }
}
