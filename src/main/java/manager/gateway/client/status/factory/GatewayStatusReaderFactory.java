package manager.gateway.client.status.factory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.status.GatewayStatusReader;
import manager.gateway.client.status.model.PortReading;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;

@Component
public class GatewayStatusReaderFactory {

    private final Map<Protocol, GatewayStatusReader> readers;

    public GatewayStatusReaderFactory(List<GatewayStatusReader> readerList) {
        Map<Protocol, GatewayStatusReader> copyMap = new HashMap<>();
        for (GatewayStatusReader reader : readerList) {
            copyMap.put(reader.protocol(), reader);
        }
        this.readers = Map.copyOf(copyMap);
    }

    public List<PortReading> readAll(GatewayEntity gateway) {
        GatewayStatusReader reader = readers.get(gateway.getProtocol());
        if (reader == null) {
            throw new UnsupportedConfigurationException(
                    "No status reader for protocol: " + gateway.getProtocol());
        }
        return reader.readAll(gateway);
    }
}
