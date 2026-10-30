package manager.gateway.model.dto;

import org.hibernate.validator.constraints.IpAddress;

import manager.gateway.model.attributes.Protocol;

public record GatewayPatchDTO(
        String name,
        @IpAddress(type = IpAddress.Type.IPv4)
        String ipAddress,
        Protocol protocol,
        String credentials,
        Boolean stateUpdatesEnabled
) {}
