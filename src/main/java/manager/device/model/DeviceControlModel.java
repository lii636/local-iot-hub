package manager.device.model;

import java.util.UUID;

import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.gateway.model.attributes.Protocol;

/**
 * Non-JPA device snapshot for control (encode / validate / dispatch).
 */
public record DeviceControlModel(
        UUID id,
        UUID gatewayId,
        Protocol protocol,
        DeviceType type,
        Integer port,
        DeviceState state
) {}
