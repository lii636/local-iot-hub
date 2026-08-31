package manager.gateway.client.status.model;

import manager.device.model.attributes.DeviceState;

public record PortReading(int port, DeviceState digitalState, Integer pwmLevel) {

    public static PortReading digital(int port, DeviceState state) {
        return new PortReading(port, state, null);
    }

    public static PortReading pwm(int port, int level) {
        return new PortReading(port, null, level);
    }
}
