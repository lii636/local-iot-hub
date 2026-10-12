package manager.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import manager.exception.shared.ErrorResponseWriter;
import manager.exception.shared.GenericExceptionHandler;
import manager.exception.shared.SecurityAuthHandlers;
import manager.infrastructure.security.AdminUserDetailsService;
import manager.infrastructure.security.ApiAuthorizationSpec;
import manager.infrastructure.security.SecurityConfig;
import manager.infrastructure.security.UserMdcFilter;

@WebMvcTest(SpaController.class)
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
class SpaControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void home_forwardsToIndex() throws Exception {
        mockMvc.perform(get("/home"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/home/index.html"));
    }

    @Test
    void homeDeepLink_forwardsToIndex() throws Exception {
        mockMvc.perform(get("/home/admin"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/home/index.html"));
    }

    @Test
    void homeAssets_isNotHandledBySpaController() throws Exception {
        mockMvc.perform(get("/home/assets/index.js"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("not_found"))
                .andExpect(jsonPath("$.message").value("Resource not found"));
    }
}
