package manager.control.service.component.validation;

import manager.control.encoder.key.EncoderKey;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.DeviceControlModel;

public interface CommandValidator {
    EncoderKey key();

    void validate(DeviceControlModel device, SwitchCommand cmd);
}
