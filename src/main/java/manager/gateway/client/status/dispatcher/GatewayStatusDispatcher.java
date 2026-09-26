package manager.gateway.client.status.dispatcher;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.model.PortReading;
import manager.gateway.client.status.GatewayStatusReader;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;

@Component
public class GatewayStatusDispatcher {

    private final Map<Protocol, GatewayStatusReader> readers;

    public GatewayStatusDispatcher(List<GatewayStatusReader> readerBeans) {
        Map<Protocol, GatewayStatusReader> registry = new HashMap<>();
        for (GatewayStatusReader reader : readerBeans) {
            Protocol key = reader.protocol();
            if (registry.put(key, reader) != null) {
                throw new IllegalStateException("Duplicate status reader registered for " + key);
            }
        }
        this.readers = Map.copyOf(registry);
    }

    public List<PortReading> readStatus(GatewayConnection gateway) {
        Protocol key = gateway.protocol();
        GatewayStatusReader reader = readers.get(key);
        if (reader == null) {
            throw new UnsupportedConfigurationException("No status reader registered for " + key);
        }
        return reader.readStatus(gateway);
    }
}
