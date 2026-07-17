package manager.support;

import java.util.UUID;

import manager.device.model.DeviceControlModel;
import manager.device.model.DeviceRefreshModel;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.entity.DeviceEntity;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.entity.GatewayEntity;

public final class TestFixtures {

    private TestFixtures() {
    }

    public static GatewayEntity gateway() {
        return gateway("10.0.0.1", "sec");
    }

    public static GatewayEntity gateway(String ipAddress, String credentials) {
        GatewayEntity gateway = new GatewayEntity();
        gateway.setId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        gateway.setName("gateway");
        gateway.setIpAddress(ipAddress);
        gateway.setProtocol(Protocol.MEGA_D);
        gateway.setCredentials(credentials);
        gateway.setStateUpdatesEnabled(false);
        return gateway;
    }

    public static GatewayConnection gatewayConnection() {
        return gatewayConnection("10.0.0.1", "sec");
    }

    public static GatewayConnection gatewayConnection(String ipAddress, String credentials) {
        return new GatewayConnection(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "gateway",
                ipAddress,
                Protocol.MEGA_D,
                credentials,
                false);
    }

    public static GatewayDTO gatewayDto() {
        return new GatewayDTO(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "gateway",
                "10.0.0.1",
                Protocol.MEGA_D,
                false,
                true);
    }

    public static DeviceEntity simpleLight(int port) {
        return device("light", DeviceType.SIMPLE_LIGHT, port);
    }

    public static DeviceEntity dimmableLight(int port) {
        return device("dimmer", DeviceType.DIMMABLE_LIGHT, port);
    }

    public static DeviceEntity device(String name, DeviceType type, int port) {
        DeviceEntity device = new DeviceEntity();
        device.setId(UUID.fromString("22222222-2222-2222-2222-222222222222"));
        device.setGateway(gateway());
        device.setType(type);
        device.setName(name);
        device.setPort(port);
        device.setRoom("room");
        device.setState(DeviceState.UNKNOWN);
        return device;
    }

    public static DeviceControlModel simpleLightControl(int port) {
        return controlModel(DeviceType.SIMPLE_LIGHT, port);
    }

    public static DeviceControlModel dimmableLightControl(int port) {
        return controlModel(DeviceType.DIMMABLE_LIGHT, port);
    }

    public static DeviceControlModel controlModel(DeviceType type, int port) {
        return new DeviceControlModel(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                Protocol.MEGA_D,
                type,
                port,
                DeviceState.UNKNOWN);
    }

    public static DeviceRefreshModel refreshModel(DeviceType type, int port) {
        return new DeviceRefreshModel(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                port,
                type);
    }
}
