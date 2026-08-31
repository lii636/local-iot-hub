package manager.exception.shared;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import manager.exception.model.InvalidDeviceCategoryException;
import manager.exception.model.InvalidSwitchActionException;
import manager.exception.model.StateUpdatesNotEnabledException;
import manager.exception.model.UnsupportedCommandException;
import manager.exception.model.UnsupportedConfigurationException;
import manager.exception.shared.response.ErrorResponseDTO;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponseDTO> warn(String message, HttpStatus status) {
        ErrorResponseDTO error = new ErrorResponseDTO(message);
        log.warn(error.toString());
        return ResponseEntity.status(status).body(error);
    }


    private ResponseEntity<ErrorResponseDTO> warn(Throwable e, HttpStatus status) {
        return warn(e.getMessage(), status);
    }


    private ResponseEntity<ErrorResponseDTO> error(String message, HttpStatus status, Throwable e) {
        ErrorResponseDTO error = new ErrorResponseDTO(message);
        log.error(error.toString(), e);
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
        return warn(formatValidationErrors(e), HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDTO> handleMalformedBody(HttpMessageNotReadableException e) {
        return warn("Malformed request body", HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponseDTO> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return warn("Invalid parameter value", HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler({
            InvalidSwitchActionException.class,
            InvalidDeviceCategoryException.class,
            UnsupportedCommandException.class,
            UnsupportedConfigurationException.class,
            StateUpdatesNotEnabledException.class
    })
    public ResponseEntity<ErrorResponseDTO> handleDomainException(RuntimeException e) {
        return warn(e, HttpStatus.BAD_REQUEST);
    }


    // 404
    @ExceptionHandler({
            EntityNotFoundException.class,
            NoResourceFoundException.class
    })
    public ResponseEntity<ErrorResponseDTO> handleNotFound(Exception e) {
        return warn(e, HttpStatus.NOT_FOUND);
    }


    // 405
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponseDTO> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return warn("Method not allowed", HttpStatus.METHOD_NOT_ALLOWED);
    }


    // 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleUnexpectedException(Exception e) {
        return error("An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR, e);
    }
    
}
