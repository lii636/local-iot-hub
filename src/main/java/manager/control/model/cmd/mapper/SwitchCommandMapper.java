package manager.control.model.cmd.mapper;

import java.util.Optional;

import org.springframework.stereotype.Component;

import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.Toggle;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.control.model.cmd.attributes.SwitchAction;
import manager.exception.model.InvalidSwitchActionException;

@Component
public class SwitchCommandMapper {
    public SwitchCommand toCommand(SwitchAction action, Integer level) throws InvalidSwitchActionException{
        return
            switch (action){
                case TURN_ON -> new TurnOn(Optional.ofNullable(level));
                case TURN_OFF -> new TurnOff();
                case TOGGLE -> new Toggle();
                default -> throw new InvalidSwitchActionException("Switch action is invalid: " + action);
            };
    }    

    public SwitchAction toAction(SwitchCommand cmd) {
        return switch (cmd) {
            case TurnOn ignored -> SwitchAction.TURN_ON;
            case TurnOff ignored -> SwitchAction.TURN_OFF;
            case Toggle ignored -> SwitchAction.TOGGLE;
        };
    }
}
