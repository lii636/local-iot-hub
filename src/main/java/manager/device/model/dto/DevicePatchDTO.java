package manager.device.model.dto;

import manager.device.model.attributes.DeviceType;

public record DevicePatchDTO(
        DeviceType type,
        String name,
        Integer port,
        String room
) {}
