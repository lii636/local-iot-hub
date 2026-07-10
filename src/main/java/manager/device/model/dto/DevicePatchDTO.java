package manager.device.model.dto;

import lombok.Value;
import manager.device.model.attributes.DeviceType;

@Value
public class DevicePatchDTO {

    String gatewayName;

    DeviceType type;

    String name;

    Integer port;

}
