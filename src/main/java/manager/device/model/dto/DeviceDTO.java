package manager.device.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.Value;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;

import java.util.UUID;

@Value
public class DeviceDTO {
    @Null
    UUID id;

    @Null
    UUID gatewayId;

    @NotNull
    DeviceType type;

    @NotNull
    String name;

    @NotNull
    Integer port;

    String room;

    @Null
    DeviceState state;

    @Null
    Integer level;

    @Null
    Integer lastNonZeroLevel;
}
