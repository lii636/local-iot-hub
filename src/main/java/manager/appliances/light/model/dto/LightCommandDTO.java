package manager.appliances.light.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Value;
import manager.control.model.cmd.attributes.SwitchAction;

@Value
public class LightCommandDTO {

    @NotNull
    SwitchAction switchAction;

    Integer brightness;

}
