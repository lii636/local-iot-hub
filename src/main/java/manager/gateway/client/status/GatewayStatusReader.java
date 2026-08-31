package manager.gateway.client.status;

import java.util.List;

import manager.gateway.client.status.model.PortReading;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;

public interface GatewayStatusReader {

    Protocol protocol();

    List<PortReading> readAll(GatewayEntity gateway);
}
