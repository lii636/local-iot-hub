package manager.control.encoder.cmd.megad.light;

import org.springframework.stereotype.Component;

import manager.control.encoder.cmd.CommandEncoder;
import manager.control.encoder.key.EncoderKey;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceType;
import manager.gateway.client.payload.EncodedCommand;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.attributes.Protocol;

@Component
public class MegaDDimmableLightEncoder implements CommandEncoder {

    @Override
    public EncoderKey key() {
        return new EncoderKey(Protocol.MEGA_D, DeviceType.DIMMABLE_LIGHT);
    }

    @Override
    public EncodedCommand encode(DeviceControlModel device, SwitchCommand cmd) {
        int port = device.port();
        String path = switch (cmd) {
            case TurnOn(var level) -> "?pt=" + port + "&pwm=" + level.orElseThrow(() -> new IllegalArgumentException(
                    "Dimmable encoder requires TurnOn with explicit level"));
            case TurnOff ignored -> "?pt=" + port + "&pwm=0";
        };
        return new MegaDCmdPayload(path);
    }
}
