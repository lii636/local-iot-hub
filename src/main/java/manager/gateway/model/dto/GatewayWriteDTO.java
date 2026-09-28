package manager.gateway.model.dto;

import java.util.UUID;

import org.hibernate.validator.constraints.IpAddress;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.Value;
import manager.gateway.model.attributes.Protocol;

@Value
public class GatewayWriteDTO {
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

    /**
     * Optional on the wire. {@code null} / omitted means {@code false} on create and PUT
     * (full replace) — it does not preserve the prior value. Use PATCH to change only this flag.
     */
    Boolean stateUpdatesEnabled;
}
