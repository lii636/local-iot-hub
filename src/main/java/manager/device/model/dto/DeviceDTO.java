package manager.device.model.dto;

import java.util.UUID;

import lombok.Value;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;

@Value
public class DeviceDTO {
    UUID id;
    UUID gatewayId;
    DeviceType type;
    String name;
    Integer port;
    String room;
    DeviceState state;
    Integer level;
    Integer lastNonZeroLevel;
}
