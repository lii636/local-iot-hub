package manager.appliances.model.dto;

public record CommandResponseDTO(
        Integer statusCode,
        String body
) {}
