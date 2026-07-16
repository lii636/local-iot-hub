package manager.control.service.component;

import org.springframework.stereotype.Component;

import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.Toggle;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.attributes.DeviceCategory;
import manager.device.model.entity.DeviceEntity;
import manager.exception.model.InvalidDeviceCategoryException;
import manager.exception.model.UnsupportedCommandException;

@Component
public class DeviceCapabilityValidator {

    // TODO layered validation in the future

    public void validate(DeviceEntity device, SwitchCommand cmd, DeviceCategory category){
        validateCategory(device, category);
        validateCapability(device,cmd);
    }    

    private void validateCategory(DeviceEntity device, DeviceCategory category) {
        if (device.getType().getCategory() != category) {
            throw new InvalidDeviceCategoryException(
                    "Device type " + device.getType() + " is not controllable via " + category);
        }
    }

    private void validateCapability(DeviceEntity device, SwitchCommand cmd) {
        switch (cmd) {
            case TurnOn(var level) -> {
                if (level.isPresent() && !device.getType().isSupportsLevel()) {
                    throw new UnsupportedCommandException(
                            "Device type " + device.getType() + " does not support level switch");
                }
            }
            case TurnOff ignored -> { }
            case Toggle ignored -> { }
        }
    }
}
