package manager.control.service.component.validation.dispatcher;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.control.key.ControlKey;
import manager.control.model.cmd.SwitchCommand;
import manager.control.service.component.validation.CommandValidator;
import manager.device.model.DeviceControlModel;
import manager.exception.model.UnsupportedConfigurationException;

@Component
public class CommandValidatorDispatcher {

    private final Map<ControlKey, CommandValidator> validators;

    public CommandValidatorDispatcher(List<CommandValidator> validatorBeans) {
        Map<ControlKey, CommandValidator> registry = new HashMap<>();
        for (CommandValidator validator : validatorBeans) {
            ControlKey key = validator.key();
            if (registry.put(key, validator) != null) {
                throw new IllegalStateException("Duplicate validator registered for " + key);
            }
        }
        this.validators = Map.copyOf(registry);
    }

    public void validate(DeviceControlModel device, SwitchCommand cmd) {
        ControlKey key = new ControlKey(device.protocol(), device.type());
        CommandValidator validator = validators.get(key);
        if (validator == null) {
            throw new UnsupportedConfigurationException("No validator registered for " + key);
        }
        validator.validate(device, cmd);
    }
}
