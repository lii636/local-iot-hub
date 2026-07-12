package manager.control.model.cmd;

import java.util.Optional;

public record TurnOn(Optional<Integer> level) implements SwitchCommand{
} 
    
