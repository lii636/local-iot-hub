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
import manager.infrastructure.http.HttpResponse;

@Component
public class GatewayClientDispatcher {
    private final Map<Protocol, GatewayClient> clients;

    public GatewayClientDispatcher(List<GatewayClient> clientList) {
        Map<Protocol, GatewayClient> registry = new HashMap<>();
        for (GatewayClient client : clientList) {
            Protocol key = client.protocol();
            if (registry.put(key, client) != null) {
                throw new IllegalStateException("Duplicate gateway client registered for " + key);
            }
        }
        this.clients = Map.copyOf(registry);
    }

    public HttpResponse exec(GatewayConnection gateway, EncodedCommand encodedCommand) {
        Protocol key = gateway.protocol();
        GatewayClient client = clients.get(key);
        if (client == null) {
            throw new UnsupportedConfigurationException("No gateway client registered for " + key);
        }
        return client.exec(gateway, encodedCommand);
    }
}
