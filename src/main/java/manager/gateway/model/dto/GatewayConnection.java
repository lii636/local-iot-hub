package manager.gateway.model.dto;

import java.util.UUID;

import manager.gateway.model.attributes.Protocol;

public record GatewayConnection(
        UUID id,
        String name,
        String ipAddress,
        Protocol protocol,
        String credentials,
        Boolean stateUpdatesEnabled
) {}
