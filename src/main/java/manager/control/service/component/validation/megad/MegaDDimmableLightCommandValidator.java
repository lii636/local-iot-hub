package manager.control.service.component.validation.megad;

import java.util.Optional;

import org.springframework.stereotype.Component;

import manager.control.encoder.key.EncoderKey;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.control.service.component.validation.CommandValidator;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceType;
import manager.exception.model.UnsupportedCommandException;
import manager.gateway.model.attributes.Protocol;

@Component
public class MegaDDimmableLightCommandValidator implements CommandValidator {

    private static final int MIN_LEVEL = 0;
    private static final int MAX_LEVEL = 255;

    @Override
    public EncoderKey key() {
        return new EncoderKey(Protocol.MEGA_D, DeviceType.DIMMABLE_LIGHT);
    }

    @Override
    public void validate(DeviceControlModel device, SwitchCommand cmd) {
        switch (cmd) {
            case TurnOn(Optional<Integer> level) -> {
                if (level.isEmpty()) {
                    throw new UnsupportedCommandException(
                            "MegaD dimmable light cannot TurnOn without level");
                }
                int value = level.get();
                if (value < MIN_LEVEL || value > MAX_LEVEL) {
                    throw new UnsupportedCommandException(
                            "MegaD level must be between " + MIN_LEVEL + " and " + MAX_LEVEL);
                }
            }
            case TurnOff ignored -> { }
        }
    }
}
