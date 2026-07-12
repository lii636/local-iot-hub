package manager.light.model.dto;

import lombok.Value;
import manager.control.cmd.attributes.SwitchAction;

@Value
public class LightCommandDTO {
    
    SwitchAction switchAction;

    // TODO add more fields in version 2

}
