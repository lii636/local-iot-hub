package manager.device.controller;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import manager.device.refresh.DeviceStateRefreshService;
import manager.exception.shared.GlobalExceptionHandler;

@WebMvcTest(StateRefreshController.class)
@Import(GlobalExceptionHandler.class)
class StateRefreshControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceStateRefreshService deviceStateRefreshService;

    @Test
    void refresh_returns202() throws Exception {
        mockMvc.perform(post("/state/refresh"))
                .andExpect(status().isAccepted());

        verify(deviceStateRefreshService).requestRefresh(false);
    }

    @Test
    void refresh_forceTrue() throws Exception {
        mockMvc.perform(post("/state/refresh").param("force", "true"))
                .andExpect(status().isAccepted());

        verify(deviceStateRefreshService).requestRefresh(true);
    }

    @Test
    void refresh_noEnabledGateways_returns202() throws Exception {
        mockMvc.perform(post("/state/refresh"))
                .andExpect(status().isAccepted());

        verify(deviceStateRefreshService).requestRefresh(false);
    }
}
