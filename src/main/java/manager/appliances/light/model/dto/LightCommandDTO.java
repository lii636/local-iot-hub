package manager.appliances.light.model.dto;

import jakarta.validation.constraints.NotNull;
import manager.appliances.light.model.attributes.LightSwitchAction;

public record LightCommandDTO(
        @NotNull
        LightSwitchAction switchAction,
        Integer brightness
) {}
