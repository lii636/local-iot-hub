package manager.control.encoder.cmd.megad.light;

import org.springframework.stereotype.Component;

import manager.control.encoder.cmd.CommandEncoder;
import manager.control.encoder.key.EncoderKey;
import manager.control.encoder.payload.EncodedCommand;
import manager.control.encoder.payload.MegaDCmdPayload;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.attributes.DeviceType;
import manager.device.model.entity.DeviceEntity;
import manager.gateway.model.attributes.Protocol;

@Component
public class MegaDDimmableLightEncoder implements CommandEncoder {

    @Override
    public EncoderKey key() {
        return new EncoderKey(Protocol.MEGA_D, DeviceType.DIMMABLE_LIGHT);
    }

    @Override
    public EncodedCommand encode(DeviceEntity device, SwitchCommand cmd) {
        int port = device.getPort();
        String payload = switch (cmd) {
            case TurnOn(var level) -> "?pt=" + port + "&pwm=" + level.orElseThrow(() -> new IllegalArgumentException(
                    "Dimmable encoder requires TurnOn with explicit level"));
            case TurnOff ignored -> "?pt=" + port + "&pwm=0";
        };
        return new MegaDCmdPayload(payload);
    }
}
