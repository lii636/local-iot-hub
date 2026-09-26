package manager.control.encoder.cmd.megad.light;

import org.springframework.stereotype.Component;

import manager.control.encoder.cmd.SwitchCommandEncoder;
import manager.control.key.ControlKey;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceType;
import manager.gateway.client.payload.EncodedCommand;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.attributes.Protocol;

@Component
public class MegaDSimpleLightEncoder implements SwitchCommandEncoder {

    @Override
    public ControlKey key() {
        return new ControlKey(Protocol.MEGA_D, DeviceType.SIMPLE_LIGHT);
    }

    @Override
    public EncodedCommand encode(DeviceControlModel device, SwitchCommand cmd) {
        int port = device.port();
        String path = switch (cmd) {
            case TurnOff ignored -> "?cmd=" + port + ":0";
            case TurnOn ignored -> "?cmd=" + port + ":1";
        };
        return new MegaDCmdPayload(path);
    }
}
