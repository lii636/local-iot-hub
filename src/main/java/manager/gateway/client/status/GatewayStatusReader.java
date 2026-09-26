package manager.gateway.client.status;

import java.util.List;

import manager.gateway.client.model.PortReading;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;

public interface GatewayStatusReader {
    Protocol protocol();

    List<PortReading> readStatus(GatewayConnection gateway);
}
