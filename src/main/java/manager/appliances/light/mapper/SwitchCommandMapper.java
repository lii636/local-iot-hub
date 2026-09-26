package manager.appliances.light.mapper;

import java.util.Optional;

import org.springframework.stereotype.Component;

import manager.appliances.light.model.attributes.LightSwitchAction;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;

@Component
public class SwitchCommandMapper {

    public SwitchCommand toCommand(LightSwitchAction action, Integer level) {
        return switch (action) {
            case TURN_ON -> new TurnOn(Optional.ofNullable(level));
            case TURN_OFF -> new TurnOff();
        };
    }
}
