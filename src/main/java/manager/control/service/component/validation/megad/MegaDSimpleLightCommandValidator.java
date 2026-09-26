package manager.control.service.component.validation.megad;

import org.springframework.stereotype.Component;

import manager.control.key.ControlKey;
import manager.control.model.cmd.SwitchCommand;
import manager.control.service.component.validation.CommandValidator;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceType;
import manager.gateway.model.attributes.Protocol;

/** Explicit no-op: simple lights have no protocol-specific switch constraints. */
@Component
public class MegaDSimpleLightCommandValidator implements CommandValidator {

    @Override
    public ControlKey key() {
        return new ControlKey(Protocol.MEGA_D, DeviceType.SIMPLE_LIGHT);
    }

    @Override
    public void validate(DeviceControlModel device, SwitchCommand cmd) {
        // no protocol-specific checks
    }
}
