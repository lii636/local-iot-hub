package manager.gateway.client.megad;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import manager.gateway.client.GatewayClient;
import manager.gateway.client.payload.EncodedCommand;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.CommandResponse;
import manager.infrastructure.http.HttpExecutor;

@Component
@AllArgsConstructor
public class MegaDGatewayClient implements GatewayClient {

    private final HttpExecutor httpExecutor;

    @Override
    public Protocol protocol() {
        return Protocol.MEGA_D;
    }

    @Override
    public CommandResponse exec(GatewayConnection gateway, EncodedCommand encodedCommand) {
        return switch (encodedCommand) {
            case MegaDCmdPayload cmd -> httpExecutor.get(MegaDUrl.of(gateway, cmd.path()));
        };
    }
}
