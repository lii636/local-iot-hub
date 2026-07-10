package manager.device.model.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.Value;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;

@Value
public class DeviceDTO {
    @Null
    Long id;

    @NotNull
    String gatewayName;

    @NotNull
    DeviceType type;

    @NotNull
    String name;

    @NotNull
    Integer port;

    @Null
    DeviceState state;


}
