package manager.gateway.client;

import manager.control.encoder.payload.EncodedCommand;
import manager.control.model.response.CommandResponse;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;

public interface GatewayClient {
    Protocol protocol();
    CommandResponse exec(GatewayEntity entity, EncodedCommand cmd );
}
