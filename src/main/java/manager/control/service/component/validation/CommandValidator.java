package manager.control.service.component.validation;

import manager.control.key.ControlKey;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.DeviceControlModel;

public interface CommandValidator {
    ControlKey key();

    void validate(DeviceControlModel device, SwitchCommand cmd);
}
