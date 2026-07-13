package manager.control.encoder.key;

import manager.device.model.attributes.DeviceType;
import manager.gateway.model.attributes.Protocol;

public record EncoderKey(Protocol protocol, DeviceType deviceType) {}
