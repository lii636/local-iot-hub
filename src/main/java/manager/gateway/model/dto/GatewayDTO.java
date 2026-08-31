package manager.gateway.model.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import manager.gateway.model.attributes.Protocol;
import org.hibernate.validator.constraints.IpAddress;
import lombok.Value;

import java.util.UUID;

@Value
public class GatewayDTO {
    @Null
    UUID id;

    @NotNull
    String name;

    @NotNull
    @IpAddress(type = IpAddress.Type.IPv4)
    String ipAddress;

    @NotNull
    Protocol protocol;

    @NotNull
    String credentials;

    Boolean stateUpdatesEnabled;

}
