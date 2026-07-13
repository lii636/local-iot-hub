package manager.exception.shared.response;

import java.time.LocalDateTime;

import lombok.Value;



@Value
public class ErrorResponseDTO {

    String message;

    LocalDateTime timestamp;

    public ErrorResponseDTO(String message) {
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
}
