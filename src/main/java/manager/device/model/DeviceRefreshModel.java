package manager.device.model;

import java.util.UUID;

import manager.device.model.attributes.DeviceType;

/**
 * Non-JPA device snapshot for state refresh (port matching / apply).
 */
public record DeviceRefreshModel(
        UUID id,
        Integer port,
        DeviceType type
) {}
