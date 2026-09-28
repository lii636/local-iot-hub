package manager.appliances.light.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import java.util.UUID;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import manager.appliances.light.mapper.SwitchCommandMapper;
import manager.appliances.light.model.attributes.LightSwitchAction;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.control.service.SwitchControlService;
import manager.device.model.attributes.DeviceCategory;
import manager.exception.model.InvalidDeviceCategoryException;
import manager.exception.model.ResourceNotFoundException;
import manager.exception.model.UnsupportedCommandException;
import manager.exception.model.UnsupportedConfigurationException;
import manager.exception.shared.GlobalExceptionHandler;
import manager.infrastructure.http.HttpResponse;

@WebMvcTest(LightController.class)
@Import(GlobalExceptionHandler.class)
class LightControllerWebMvcTest {

    private static final UUID GATEWAY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DEVICE_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SwitchControlService switchControlService;

    @MockitoBean
    private SwitchCommandMapper switchCommandMapper;

    @Test
    void lightAction_validBody_returns200() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(LightSwitchAction.TURN_ON, null)).thenReturn(cmd);
        when(switchControlService.exec(eq(GATEWAY_ID), eq(DEVICE_ID), eq(cmd), eq(DeviceCategory.LIGHT)))
                .thenReturn(new HttpResponse(200, "OK"));

        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.body").value("OK"));
    }

    @Test
    void lightAction_turnOff_returns200() throws Exception {
        TurnOff cmd = new TurnOff();
        when(switchCommandMapper.toCommand(LightSwitchAction.TURN_OFF, null)).thenReturn(cmd);
        when(switchControlService.exec(eq(GATEWAY_ID), eq(DEVICE_ID), eq(cmd), eq(DeviceCategory.LIGHT)))
                .thenReturn(new HttpResponse(200, "OK"));

        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_OFF"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.body").value("OK"));
    }

    @Test
    void lightAction_gatewayNon2xx_returnsSameHttpStatus() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(LightSwitchAction.TURN_ON, null)).thenReturn(cmd);
        when(switchControlService.exec(eq(GATEWAY_ID), eq(DEVICE_ID), eq(cmd), eq(DeviceCategory.LIGHT)))
                .thenReturn(new HttpResponse(502, "Bad Gateway"));

        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON"
                                }
                                """))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.statusCode").value(502))
                .andExpect(jsonPath("$.body").value("Bad Gateway"));
    }

    @Test
    void lightAction_unknownSwitchAction_returns400() throws Exception {
        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "NOT_A_REAL_ACTION"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("bad_request"))
                .andExpect(jsonPath("$.message").value("Malformed request body"));
    }

    @Test
    void lightAction_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not-json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("bad_request"))
                .andExpect(jsonPath("$.message").value("Malformed request body"));
    }

    @Test
    void lightAction_missingSwitchAction_returns400() throws Exception {
        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "brightness": 50
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.message").value(Matchers.containsString("switchAction")));
    }

    @Test
    void lightAction_deviceNotFound_returns404() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(any(), any())).thenReturn(cmd);
        when(switchControlService.exec(eq(GATEWAY_ID), eq(DEVICE_ID), eq(cmd), eq(DeviceCategory.LIGHT)))
                .thenThrow(new ResourceNotFoundException("Device not found with id: " + DEVICE_ID));

        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("not_found"))
                .andExpect(jsonPath("$.message").value("Device not found with id: " + DEVICE_ID));
    }

    @Test
    void lightAction_unsupportedCommand_returns400() throws Exception {
        TurnOn cmd = new TurnOn(Optional.of(50));
        when(switchCommandMapper.toCommand(LightSwitchAction.TURN_ON, 50)).thenReturn(cmd);
        when(switchControlService.exec(eq(GATEWAY_ID), eq(DEVICE_ID), eq(cmd), eq(DeviceCategory.LIGHT)))
                .thenThrow(new UnsupportedCommandException(
                        "Device type SIMPLE_LIGHT does not support level switch"));

        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON",
                                  "brightness": 50
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("invalid_command"))
                .andExpect(jsonPath("$.message")
                        .value("Device type SIMPLE_LIGHT does not support level switch"));
    }

    @Test
    void lightAction_unsupportedConfiguration_returns501() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(LightSwitchAction.TURN_ON, null)).thenReturn(cmd);
        when(switchControlService.exec(eq(GATEWAY_ID), eq(DEVICE_ID), eq(cmd), eq(DeviceCategory.LIGHT)))
                .thenThrow(new UnsupportedConfigurationException(
                        "No encoder registered for ControlKey[protocol=MEGA_D, deviceType=DIMMABLE_LIGHT]"));

        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON"
                                }
                                """))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.code").value("unsupported_configuration"))
                .andExpect(jsonPath("$.message").value(Matchers.containsString("No encoder registered")));
    }

    @Test
    void lightAction_invalidDeviceCategory_returns400() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(LightSwitchAction.TURN_ON, null)).thenReturn(cmd);
        when(switchControlService.exec(eq(GATEWAY_ID), eq(DEVICE_ID), eq(cmd), eq(DeviceCategory.LIGHT)))
                .thenThrow(new InvalidDeviceCategoryException(
                        "Device type SIMPLE_LIGHT is not controllable via LIGHT"));

        mockMvc.perform(post("/gateways/{gatewayId}/devices/lights/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("invalid_category"))
                .andExpect(jsonPath("$.message")
                        .value("Device type SIMPLE_LIGHT is not controllable via LIGHT"));
    }
}
