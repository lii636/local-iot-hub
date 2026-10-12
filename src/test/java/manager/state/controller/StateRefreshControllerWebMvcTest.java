package manager.state.controller;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import manager.exception.shared.ErrorResponseWriter;
import manager.exception.shared.GenericExceptionHandler;
import manager.exception.shared.SecurityAuthHandlers;
import manager.infrastructure.security.AdminUserDetailsService;
import manager.infrastructure.security.ApiAuthorizationSpec;
import manager.infrastructure.security.SecurityConfig;
import manager.infrastructure.security.UserMdcFilter;
import manager.state.service.GatewayRefreshService;

@WebMvcTest(StateRefreshController.class)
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
class StateRefreshControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GatewayRefreshService gatewayRefreshService;

    @Test
    void refresh_returns202() throws Exception {
        mockMvc.perform(post("/state/refresh"))
                .andExpect(status().isAccepted());

        verify(gatewayRefreshService).requestRefresh(false);
    }

    @Test
    void refresh_forceTrue() throws Exception {
        mockMvc.perform(post("/state/refresh").param("force", "true"))
                .andExpect(status().isAccepted());

        verify(gatewayRefreshService).requestRefresh(true);
    }
}
