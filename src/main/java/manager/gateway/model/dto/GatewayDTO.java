package manager.gateway.model.dto;

import java.util.UUID;

import lombok.Value;
import manager.gateway.model.attributes.Protocol;

@Value
public class GatewayDTO {
    UUID id;
    String name;
    String ipAddress;
    Protocol protocol;
    Boolean stateUpdatesEnabled;
    Boolean credentialsConfigured;
}
