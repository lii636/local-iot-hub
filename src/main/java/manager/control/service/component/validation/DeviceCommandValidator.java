package manager.control.service.component.validation;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.attributes.DeviceCategory;
import manager.device.model.entity.DeviceEntity;

@Component
@AllArgsConstructor
public class DeviceCommandValidator {

    private final DeviceCapabilityValidator deviceCapabilityValidator;
    private final CommandValidatorFactory commandValidatorFactory;

    public void validate(DeviceEntity device, SwitchCommand cmd, DeviceCategory category) {
        deviceCapabilityValidator.validate(device, cmd, category);
        commandValidatorFactory.validate(device, cmd);
    }
}
