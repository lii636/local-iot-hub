package manager.gateway.client;

import manager.gateway.client.payload.EncodedCommand;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.CommandResponse;

public interface GatewayClient {
    Protocol protocol();
    CommandResponse exec(GatewayConnection gateway, EncodedCommand cmd);
}
