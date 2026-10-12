package manager.infrastructure.security;

import static manager.support.SecurityTestSupport.adminBasic;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import manager.appliances.light.controller.LightController;
import manager.appliances.light.mapper.SwitchCommandMapper;
import manager.appliances.light.model.attributes.LightSwitchAction;
import manager.control.model.cmd.TurnOn;
import manager.control.service.SwitchControlService;
import manager.device.controller.DeviceController;
import manager.device.model.attributes.DeviceCategory;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.dto.DeviceWriteDTO;
import manager.device.service.DeviceService;
import manager.exception.shared.ErrorResponseWriter;
import manager.exception.shared.GenericExceptionHandler;
import manager.exception.shared.SecurityAuthHandlers;
import manager.infrastructure.http.HttpResponse;

@WebMvcTest(controllers = {DeviceController.class, LightController.class})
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
class SecurityFilterChainWebMvcTest {

    private static final UUID GATEWAY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DEVICE_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceService deviceService;

    @MockitoBean
    private SwitchControlService switchControlService;

    @MockitoBean
    private SwitchCommandMapper switchCommandMapper;

    @Test
    void lightCommand_isPublic() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(LightSwitchAction.TURN_ON, null)).thenReturn(cmd);
        when(switchControlService.exec(eq(GATEWAY_ID), eq(DEVICE_ID), eq(cmd), eq(DeviceCategory.LIGHT)))
                .thenReturn(new HttpResponse(200, "OK"));

        mockMvc.perform(post(
                                "/gateways/{gatewayId}/devices/lights/{deviceId}",
                                GATEWAY_ID,
                                DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"switchAction\": \"TURN_ON\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void deviceCreate_requiresAuth() throws Exception {
        mockMvc.perform(post("/gateways/{gatewayId}/devices", GATEWAY_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"SIMPLE_LIGHT\", \"name\": \"light\", \"port\": 1}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("unauthorized"));
    }

    @Test
    void deviceCreate_withAuth_succeeds() throws Exception {
        DeviceDTO created = new DeviceDTO(
                DEVICE_ID,
                GATEWAY_ID,
                DeviceType.SIMPLE_LIGHT,
                "light",
                11,
                "room",
                DeviceState.UNKNOWN,
                null,
                null);
        when(deviceService.create(eq(GATEWAY_ID), any(DeviceWriteDTO.class))).thenReturn(created);

        mockMvc.perform(post("/gateways/{gatewayId}/devices", GATEWAY_ID)
                        .with(adminBasic())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"SIMPLE_LIGHT\", \"name\": \"light\", \"port\": 1, \"room\": \"room\"}"))
                .andExpect(status().isCreated());
    }
}
