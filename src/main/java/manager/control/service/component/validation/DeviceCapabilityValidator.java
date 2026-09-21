package manager.control.service.component.validation;

import org.springframework.stereotype.Component;

import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceCategory;
import manager.exception.model.InvalidDeviceCategoryException;
import manager.exception.model.UnsupportedCommandException;
import manager.exception.model.UnsupportedConfigurationException;

@Component
public class DeviceCapabilityValidator {

    public void validate(DeviceControlModel device, SwitchCommand cmd, DeviceCategory category) {
        validateCategory(device, category);
        validatePort(device);
        validateCapability(device, cmd);
    }

    private void validateCategory(DeviceControlModel device, DeviceCategory category) {
        if (device.type().getCategory() != category) {
            throw new InvalidDeviceCategoryException(
                    "Device type " + device.type() + " is not controllable via " + category);
        }
    }

    private void validatePort(DeviceControlModel device) {
        if (device.port() == null) {
            throw new UnsupportedConfigurationException(
                    "Device " + device.id() + " has no port configured");
        }
    }

    private void validateCapability(DeviceControlModel device, SwitchCommand cmd) {
        switch (cmd) {
            case TurnOn(var level) -> {
                if (level.isPresent() && !Boolean.TRUE.equals(device.type().isSupportsLevel())) {
                    throw new UnsupportedCommandException(
                            "Device type " + device.type() + " does not support level switch");
                }
            }
            case TurnOff ignored -> { }
        }
    }
}
