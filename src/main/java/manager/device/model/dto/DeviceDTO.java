package manager.device.model.dto;

import java.util.UUID;

import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;

public record DeviceDTO(
        UUID id,
        UUID gatewayId,
        DeviceType type,
        String name,
        Integer port,
        String room,
        DeviceState state,
        Integer level,
        Integer lastNonZeroLevel
) {}
