package manager.exception.shared;

import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import lombok.RequiredArgsConstructor;
import manager.exception.model.InvalidDeviceCategoryException;
import manager.exception.model.ResourceNotFoundException;
import manager.exception.model.UnsupportedCommandException;
import manager.exception.model.UnsupportedConfigurationException;
import manager.exception.shared.response.ErrorResponseDTO;

@RestControllerAdvice
@RequiredArgsConstructor
public class GenericExceptionHandler {

    private final ErrorResponseWriter errorResponseWriter;

    private String formatValidationErrors(MethodArgumentNotValidException e) {
        return e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
                .collect(Collectors.joining("; "));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(MethodArgumentNotValidException e) {
        return errorResponseWriter.warn("validation_error", formatValidationErrors(e), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleMalformedBody(HttpMessageNotReadableException e) {
        return errorResponseWriter.warn("bad_request", "Malformed request body", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return errorResponseWriter.warn("bad_request", "Invalid parameter value", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(InvalidDeviceCategoryException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidDeviceCategory(InvalidDeviceCategoryException e) {
        return errorResponseWriter.warn("invalid_category", e, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnsupportedCommandException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnsupportedCommand(UnsupportedCommandException e) {
        return errorResponseWriter.warn("invalid_command", e, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnsupportedConfigurationException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnsupportedConfiguration(
            UnsupportedConfigurationException e) {
        return errorResponseWriter.warn("unsupported_configuration", e, HttpStatus.NOT_IMPLEMENTED);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(ResourceNotFoundException e) {
        return errorResponseWriter.warn("not_found", e, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleNoResourceFound(NoResourceFoundException e) {
        return errorResponseWriter.warn("not_found", "Resource not found", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return errorResponseWriter.warn("method_not_allowed", "Method not allowed", HttpStatus.METHOD_NOT_ALLOWED);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrity(DataIntegrityViolationException e) {
        return errorResponseWriter.warn("conflict", "Resource conflict", HttpStatus.CONFLICT);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException e) {
        return errorResponseWriter.warn(
                "unsupported_media_type", "Unsupported media type", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDTO> handleAuthentication(AuthenticationException e) {
        return errorResponseWriter.warn("unauthorized", "Authentication required", HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> handleAccessDenied(AccessDeniedException e) {
        return errorResponseWriter.warn("forbidden", "Access denied", HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleUnexpectedException(Exception e) {
        return errorResponseWriter.error(
                "internal_error", "An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR, e);
    }
}
