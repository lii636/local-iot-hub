package manager.control.model.response;

import lombok.Value;
import manager.control.model.cmd.attributes.SwitchAction;

@Value
public class CommandResponseDTO {

    String deviceName;

    SwitchAction action;

}
