package manager.device.model;

import java.util.UUID;

import manager.device.model.attributes.DeviceType;

public record DeviceRefreshModel(
        UUID id,
        Integer port,
        DeviceType type
) {}
