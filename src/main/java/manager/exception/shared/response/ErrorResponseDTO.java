package manager.exception.shared.response;

import java.time.LocalDateTime;

public record ErrorResponseDTO(String code, String message, LocalDateTime timestamp) {

    public ErrorResponseDTO(String code, String message) {
        this(code, message, LocalDateTime.now());
    }
}
