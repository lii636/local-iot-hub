package manager.gateway.client.megad;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import manager.control.encoder.payload.EncodedCommand;
import manager.control.encoder.payload.MegaDCmdPayload;
import manager.control.model.response.CommandResponse;
import manager.gateway.client.GatewayClient;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;
import manager.infrastructure.http.HttpExecutor;

@Component
@AllArgsConstructor
public class MegaDGatewayClient implements GatewayClient{

    private final HttpExecutor httpExecutor;

    @Override
    public Protocol protocol() {
        return Protocol.MEGA_D;
    }


    @Override
    public CommandResponse exec(GatewayEntity entity, EncodedCommand encodedCommand) {
        if (!(encodedCommand instanceof MegaDCmdPayload megaDPayload)) {
            throw new IllegalArgumentException(
                    "MegaD client expects MegaDCmdPayload, got: " + encodedCommand.getClass());
        }

        String url = "http://" + entity.getIpAddress()+"/"+entity.getCredentials()+"/?cmd="+megaDPayload.payload();

        return httpExecutor.get(url);
    }


    
}
