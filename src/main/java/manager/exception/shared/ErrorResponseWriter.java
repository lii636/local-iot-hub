package manager.exception.shared;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import manager.exception.shared.response.ErrorResponseDTO;

/**
 * Builds the shared API error JSON contract for MVC ({@link ResponseEntity}).
 * Filter-chain security adapters serialize the same {@link ErrorResponseDTO} themselves —
 * they cannot return a {@code ResponseEntity}.
 */
@Component
@Slf4j
public class ErrorResponseWriter {

    public ResponseEntity<ErrorResponseDTO> warn(String code, String message, HttpStatus status) {
        ErrorResponseDTO error = new ErrorResponseDTO(code, message);
        log.warn("Handled domain/client error code={} message={}", code, message);
        return ResponseEntity.status(status).body(error);
    }

    public ResponseEntity<ErrorResponseDTO> warn(String code, Throwable e, HttpStatus status) {
        return warn(code, e.getMessage(), status);
    }

    public ResponseEntity<ErrorResponseDTO> error(
            String code, String message, HttpStatus status, Throwable e) {
        ErrorResponseDTO error = new ErrorResponseDTO(code, message);
        log.error("Unhandled error code={} message={}", code, message, e);
        return ResponseEntity.status(status).body(error);
    }
}
