package manager.gateway.client;

import manager.gateway.client.payload.EncodedCommand;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.HttpResponse;

public interface GatewayClient {
    Protocol protocol();

    HttpResponse exec(GatewayConnection gateway, EncodedCommand cmd);
}
