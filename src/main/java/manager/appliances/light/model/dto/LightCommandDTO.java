package manager.appliances.light.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Value;
import manager.appliances.light.model.attributes.LightSwitchAction;

@Value
public class LightCommandDTO {

    @NotNull
    LightSwitchAction switchAction;

    Integer brightness;
}
