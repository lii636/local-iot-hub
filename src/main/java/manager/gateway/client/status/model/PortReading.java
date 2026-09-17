package manager.gateway.client.status.model;

import manager.device.model.attributes.DeviceState;

public record PortReading(Integer port, DeviceState digitalState, Integer level) {

    public static PortReading digital(Integer port, DeviceState state) {
        return new PortReading(port, state, null);
    }

    public static PortReading level(Integer port, int level) {
        return new PortReading(port, null, level);
    }
}
