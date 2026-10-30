package manager.gateway.model.dto;

import java.util.UUID;

import org.hibernate.validator.constraints.IpAddress;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import manager.gateway.model.attributes.Protocol;

public record GatewayWriteDTO(
        @Null
        UUID id,
        @NotNull
        String name,
        @NotNull
        @IpAddress(type = IpAddress.Type.IPv4)
        String ipAddress,
        @NotNull
        Protocol protocol,
        @NotNull
        String credentials,
        Boolean stateUpdatesEnabled
) {}
