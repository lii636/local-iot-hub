package manager.exception.shared;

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
