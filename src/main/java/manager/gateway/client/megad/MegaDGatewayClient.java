package manager.gateway.client.megad;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.gateway.client.GatewayClient;
import manager.gateway.client.payload.EncodedCommand;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.HttpExecutor;
import manager.infrastructure.http.HttpResponse;

@Slf4j
@Component
@AllArgsConstructor
public class MegaDGatewayClient implements GatewayClient {

    private final HttpExecutor httpExecutor;

    @Override
    public Protocol protocol() {
        return Protocol.MEGA_D;
    }

    @Override
    public HttpResponse exec(GatewayConnection gateway, EncodedCommand encodedCommand) {
        return switch (encodedCommand) {
            case MegaDCmdPayload cmd -> {
                log.info("Executing MegaD command gatewayId={} host={} path={}",
                        gateway.id(), gateway.ipAddress(), cmd.path());
                HttpResponse response = httpExecutor.get(MegaDUrl.of(gateway, cmd.path()));
                log.info("MegaD command finished gatewayId={} status={}",
                        gateway.id(), response.statusCode());
                yield response;
            }
        };
    }
}
