package manager.gateway.model.dto;

import java.util.UUID;

import manager.gateway.model.attributes.Protocol;

public record GatewayDTO(
        UUID id,
        String name,
        String ipAddress,
        Protocol protocol,
        Boolean stateUpdatesEnabled,
        Boolean credentialsConfigured
) {}
