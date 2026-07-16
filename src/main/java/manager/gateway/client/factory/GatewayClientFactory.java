package manager.gateway.client.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.control.encoder.payload.EncodedCommand;
import manager.control.model.response.CommandResponse;
import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.GatewayClient;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;

@Component
public class GatewayClientFactory {
    private final Map<Protocol,GatewayClient> clients;

    public GatewayClientFactory(List<GatewayClient> clientList){
        Map<Protocol,GatewayClient> copyMap = new HashMap<>();
        for (GatewayClient client : clientList){
            copyMap.put(client.protocol(), client);
        }
        this.clients = Map.copyOf(copyMap);
    }

    public CommandResponse exec(GatewayEntity entity, EncodedCommand encodedCommand){
        GatewayClient client = clients.get(entity.getProtocol());
        if (client == null) {
            throw new UnsupportedConfigurationException(
                    "No gateway client for protocol: " + entity.getProtocol());
        }

        return client.exec(entity,encodedCommand);
    }
}
