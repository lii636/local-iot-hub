package manager.appliances.model.dto;

import lombok.Value;

@Value
public class CommandResponseDTO {
    Integer statusCode;
    String body;
}
