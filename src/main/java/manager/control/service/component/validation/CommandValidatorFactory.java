package manager.control.service.component.validation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.control.encoder.key.EncoderKey;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.entity.DeviceEntity;

@Component
public class CommandValidatorFactory {

    private final Map<EncoderKey, CommandValidator> validators;

    public CommandValidatorFactory(List<CommandValidator> validatorBeans) {
        Map<EncoderKey, CommandValidator> registry = new HashMap<>();
        for (CommandValidator validator : validatorBeans) {
            registry.put(validator.key(), validator);
        }
        this.validators = Map.copyOf(registry);
    }

    public void validate(DeviceEntity device, SwitchCommand cmd) {
        EncoderKey key = new EncoderKey(
                device.getGateway().getProtocol(),
                device.getType());
        CommandValidator validator = validators.get(key);
        if (validator != null) {
            validator.validate(device, cmd);
        }
    }
}
