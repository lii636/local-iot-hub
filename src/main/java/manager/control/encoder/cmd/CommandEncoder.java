package manager.control.encoder.cmd;

import manager.control.encoder.key.EncoderKey;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.DeviceControlModel;
import manager.gateway.client.payload.EncodedCommand;

public interface CommandEncoder {
    EncoderKey key();
    EncodedCommand encode(DeviceControlModel device, SwitchCommand cmd);
}
