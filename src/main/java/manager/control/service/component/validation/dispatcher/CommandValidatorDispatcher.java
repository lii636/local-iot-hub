package manager.control.service.component.validation.dispatcher;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.control.encoder.key.EncoderKey;
import manager.control.model.cmd.SwitchCommand;
import manager.control.service.component.validation.CommandValidator;
import manager.device.model.DeviceControlModel;

@Component
public class CommandValidatorDispatcher {

    private final Map<EncoderKey, CommandValidator> validators;

    public CommandValidatorDispatcher(List<CommandValidator> validatorBeans) {
        Map<EncoderKey, CommandValidator> registry = new HashMap<>();
        for (CommandValidator validator : validatorBeans) {
            registry.put(validator.key(), validator);
        }
        this.validators = Map.copyOf(registry);
    }

    public void validate(DeviceControlModel device, SwitchCommand cmd) {
        EncoderKey key = new EncoderKey(device.protocol(), device.type());
        CommandValidator validator = validators.get(key);
        if (validator != null) {
            validator.validate(device, cmd);
        }
    }
}
