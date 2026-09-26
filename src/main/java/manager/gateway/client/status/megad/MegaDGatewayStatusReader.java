package manager.gateway.client.status.megad;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import manager.gateway.client.dispatcher.GatewayClientDispatcher;
import manager.gateway.client.megad.MegaDPortStateParser;
import manager.gateway.client.model.PortReading;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.client.status.GatewayStatusReader;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.HttpResponse;

@Component
@AllArgsConstructor
public class MegaDGatewayStatusReader implements GatewayStatusReader {

    private final GatewayClientDispatcher gatewayClientDispatcher;
    private final MegaDPortStateParser parser;

    @Override
    public Protocol protocol() {
        return Protocol.MEGA_D;
    }

    @Override
    public List<PortReading> readStatus(GatewayConnection gateway) {
        HttpResponse response = gatewayClientDispatcher.exec(gateway, MegaDCmdPayload.statusAll());
        return parser.parse(response.body());
    }
}
