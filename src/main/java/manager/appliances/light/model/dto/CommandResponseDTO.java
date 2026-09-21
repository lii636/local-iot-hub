package manager.appliances.light.model.dto;

import lombok.Value;

@Value
public class CommandResponseDTO {
    Integer statusCode;
    String body;
}
