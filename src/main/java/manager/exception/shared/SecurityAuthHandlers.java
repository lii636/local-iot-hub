package manager.exception.shared;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import manager.exception.shared.response.ErrorResponseDTO;

/**
 * Filter-chain adapter for 401/403. Owns only Security SPI → shared error contract;
 * {@link GenericExceptionHandler} owns the MVC path. Same codes/body via {@link ErrorResponseWriter}.
 */
@Component
@RequiredArgsConstructor
public class SecurityAuthHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ErrorResponseWriter errors;
    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException)
            throws IOException {
        write(response, errors.warn("unauthorized", "Authentication required", HttpStatus.UNAUTHORIZED));
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException)
            throws IOException {
        write(response, errors.warn("forbidden", "Access denied", HttpStatus.FORBIDDEN));
    }

    private void write(HttpServletResponse response, ResponseEntity<ErrorResponseDTO> entity)
            throws IOException {
        response.setStatus(entity.getStatusCode().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), entity.getBody());
    }
}
