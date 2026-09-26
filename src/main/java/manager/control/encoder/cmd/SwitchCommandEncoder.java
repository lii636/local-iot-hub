package manager.control.encoder.cmd;

import manager.control.key.ControlKey;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.DeviceControlModel;
import manager.gateway.client.payload.EncodedCommand;

public interface SwitchCommandEncoder {
    ControlKey key();

    EncodedCommand encode(DeviceControlModel device, SwitchCommand cmd);
}
