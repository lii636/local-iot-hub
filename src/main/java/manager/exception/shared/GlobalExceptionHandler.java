package manager.exception.shared;

import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import lombok.extern.slf4j.Slf4j;
import manager.exception.model.InvalidDeviceCategoryException;
import manager.exception.model.ResourceNotFoundException;
import manager.exception.model.UnsupportedCommandException;
import manager.exception.model.UnsupportedConfigurationException;
import manager.exception.shared.response.ErrorResponseDTO;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponseDTO> warn(String code, String message, HttpStatus status) {
        ErrorResponseDTO error = new ErrorResponseDTO(code, message);
        log.warn("Handled domain/client error code={} message={}", code, message);
        return ResponseEntity.status(status).body(error);
    }

    private ResponseEntity<ErrorResponseDTO> warn(String code, Throwable e, HttpStatus status) {
        return warn(code, e.getMessage(), status);
    }

    private ResponseEntity<ErrorResponseDTO> error(String code, String message, HttpStatus status, Throwable e) {
        ErrorResponseDTO error = new ErrorResponseDTO(code, message);
        log.error("Unhandled error code={} message={}", code, message, e);
        return ResponseEntity.status(status).body(error);
    }

    private String formatValidationErrors(MethodArgumentNotValidException e) {
        return e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining("; "));
    }

    // 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(MethodArgumentNotValidException e) {
        return warn("validation_error", formatValidationErrors(e), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleMalformedBody(HttpMessageNotReadableException e) {
        return warn("bad_request", "Malformed request body", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return warn("bad_request", "Invalid parameter value", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidDeviceCategoryException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidDeviceCategory(InvalidDeviceCategoryException e) {
        return warn("invalid_category", e, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnsupportedCommandException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnsupportedCommand(UnsupportedCommandException e) {
        return warn("invalid_command", e, HttpStatus.BAD_REQUEST);
    }

    // 501
    @ExceptionHandler(UnsupportedConfigurationException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnsupportedConfiguration(
            UnsupportedConfigurationException e) {
        return warn("unsupported_configuration", e, HttpStatus.NOT_IMPLEMENTED);
    }

    // 404
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(ResourceNotFoundException e) {
        return warn("not_found", e, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNoResourceFound(NoResourceFoundException e) {
        return warn("not_found", "Resource not found", HttpStatus.NOT_FOUND);
    }

    // 405
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return warn("method_not_allowed", "Method not allowed", HttpStatus.METHOD_NOT_ALLOWED);
    }

    // 409
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrity(DataIntegrityViolationException e) {
        return warn("conflict", "Resource conflict", HttpStatus.CONFLICT);
    }

    // 415
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException e) {
        return warn("unsupported_media_type", "Unsupported media type", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    // 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleUnexpectedException(Exception e) {
        return error("internal_error", "An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR, e);
    }
}
