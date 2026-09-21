package manager.control.service.component.validation;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import manager.control.model.cmd.SwitchCommand;
import manager.control.service.component.validation.dispatcher.CommandValidatorDispatcher;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceCategory;

@Component
@AllArgsConstructor
public class DeviceCommandValidator {

    private final DeviceCapabilityValidator deviceCapabilityValidator;
    private final CommandValidatorDispatcher commandValidatorDispatcher;

    public void validate(DeviceControlModel device, SwitchCommand cmd, DeviceCategory category) {
        deviceCapabilityValidator.validate(device, cmd, category);
        commandValidatorDispatcher.validate(device, cmd);
    }
}
