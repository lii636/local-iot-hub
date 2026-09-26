package manager.exception.shared.response;

import java.time.LocalDateTime;

import lombok.Value;

@Value
public class ErrorResponseDTO {

    String code;
    String message;
    LocalDateTime timestamp;

    public ErrorResponseDTO(String code, String message) {
        this.code = code;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}
