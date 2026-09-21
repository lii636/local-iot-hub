package manager.gateway.client.model;

public record PortReading(Integer port, PortDigitalState digitalState, Integer level) {

    public static PortReading digital(Integer port, PortDigitalState state) {
        return new PortReading(port, state, null);
    }

    public static PortReading level(Integer port, Integer level) {
        return new PortReading(port, null, level);
    }
}
