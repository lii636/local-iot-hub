package manager.device.model.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import manager.device.model.attributes.DeviceType;

public record DeviceWriteDTO(
        @Null
        UUID id,
        @NotNull
        DeviceType type,
        @NotNull
        String name,
        @NotNull
        Integer port,
        String room
) {}
