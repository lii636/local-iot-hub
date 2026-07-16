package manager.control.encoder.cmd;

import manager.control.encoder.key.EncoderKey;
import manager.control.encoder.payload.EncodedCommand;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.entity.DeviceEntity;


public interface CommandEncoder {
    EncoderKey key();
    EncodedCommand encode(DeviceEntity device, SwitchCommand cmd); // TODO ocp?
}
