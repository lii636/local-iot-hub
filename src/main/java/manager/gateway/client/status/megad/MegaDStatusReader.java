package manager.gateway.client.status.megad;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import manager.control.model.response.CommandResponse;
import manager.gateway.client.status.GatewayStatusReader;
import manager.gateway.client.status.model.PortReading;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;
import manager.infrastructure.http.HttpExecutor;

@Component
@AllArgsConstructor
public class MegaDStatusReader implements GatewayStatusReader {

    private final HttpExecutor httpExecutor;
    private final MegaDPortStateParser parser;

    @Override
    public Protocol protocol() {
        return Protocol.MEGA_D;
    }

    @Override
    public List<PortReading> readAll(GatewayEntity gateway) {
        String url = "http://" + gateway.getIpAddress() + "/" + gateway.getCredentials() + "/?cmd=all";
        CommandResponse response = httpExecutor.get(url);
        return parser.parse(response.body());
    }
}
