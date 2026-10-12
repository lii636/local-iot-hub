package manager.exception.shared;

import static manager.support.SecurityTestSupport.adminBasic;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import manager.gateway.controller.GatewayController;
import manager.gateway.service.GatewayService;
import manager.infrastructure.security.AdminUserDetailsService;
import manager.infrastructure.security.ApiAuthorizationSpec;
import manager.infrastructure.security.SecurityConfig;
import manager.infrastructure.security.UserMdcFilter;

@WebMvcTest(GatewayController.class)
@Import({
    GenericExceptionHandler.class,
    ErrorResponseWriter.class,
    SecurityAuthHandlers.class,
    SecurityConfig.class,
    AdminUserDetailsService.class,
    ApiAuthorizationSpec.class,
    UserMdcFilter.class
})
@Tag("unit")
class GenericExceptionHandlerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GatewayService gatewayService;

    @Test
    void wrongHttpMethod_returns405() throws Exception {
        mockMvc.perform(post("/gateways/{id}", "11111111-1111-1111-1111-111111111111")
                        .with(adminBasic()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("method_not_allowed"))
                .andExpect(jsonPath("$.message").value("Method not allowed"));
    }

    @Test
    void unexpectedException_returns500OpaqueMessage() throws Exception {
        when(gatewayService.findAll()).thenThrow(new IllegalStateException("secret internals"));

        mockMvc.perform(get("/gateways"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("internal_error"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"));
    }

    @Test
    void dataIntegrityViolation_returns409() throws Exception {
        when(gatewayService.findAll()).thenThrow(new DataIntegrityViolationException("duplicate key"));

        mockMvc.perform(get("/gateways"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("conflict"))
                .andExpect(jsonPath("$.message").value("Resource conflict"));
    }

    @Test
    void unsupportedMediaType_returns415() throws Exception {
        mockMvc.perform(post("/gateways")
                        .with(adminBasic())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("name=main"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("unsupported_media_type"))
                .andExpect(jsonPath("$.message").value("Unsupported media type"));
    }

    @Test
    void unknownRoute_returns404OpaqueMessage() throws Exception {
        mockMvc.perform(get("/no-such-route"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("not_found"))
                .andExpect(jsonPath("$.message").value("Resource not found"));
    }
}
