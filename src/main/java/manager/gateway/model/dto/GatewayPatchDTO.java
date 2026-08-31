package manager.gateway.model.dto;

import lombok.Value;
import manager.gateway.model.attributes.Protocol;
import org.hibernate.validator.constraints.IpAddress;

@Value
public class GatewayPatchDTO {

    String name;

    @IpAddress(type = IpAddress.Type.IPv4)
    String ipAddress;

    Protocol protocol;

    String credentials;

    Boolean stateUpdatesEnabled;

}
