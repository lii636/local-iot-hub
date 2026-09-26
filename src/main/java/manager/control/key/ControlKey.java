package manager.control.key;

import manager.device.model.attributes.DeviceType;
import manager.gateway.model.attributes.Protocol;

public record ControlKey(Protocol protocol, DeviceType deviceType) {}
