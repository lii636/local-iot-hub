package manager.device.controller;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import manager.device.service.DeviceStateSyncService;
import manager.exception.model.StateUpdatesNotEnabledException;
import manager.exception.shared.GlobalExceptionHandler;

@WebMvcTest(StateRefreshController.class)
@Import(GlobalExceptionHandler.class)
class StateRefreshControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceStateSyncService deviceStateSyncService;

    @Test
    void refresh_returns204() throws Exception {
        mockMvc.perform(post("/state/refresh"))
                .andExpect(status().isNoContent());

        verify(deviceStateSyncService).refreshAll(false);
    }

    @Test
    void refresh_forceTrue() throws Exception {
        mockMvc.perform(post("/state/refresh").param("force", "true"))
                .andExpect(status().isNoContent());

        verify(deviceStateSyncService).refreshAll(true);
    }

    @Test
    void refresh_noneEnabled_returns400() throws Exception {
        doThrow(new StateUpdatesNotEnabledException("State updates are not enabled for any gateway"))
                .when(deviceStateSyncService).refreshAll(false);

        mockMvc.perform(post("/state/refresh"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("State updates are not enabled for any gateway"));
    }
}
