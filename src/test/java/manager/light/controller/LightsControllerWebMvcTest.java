package manager.light.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.persistence.EntityNotFoundException;
import manager.control.model.cmd.TurnOn;
import manager.control.model.cmd.attributes.SwitchAction;
import manager.control.model.cmd.mapper.SwitchCommandMapper;
import manager.control.model.response.CommandResponse;
import manager.control.service.DeviceControlService;
import manager.exception.model.InvalidDeviceCategoryException;
import manager.exception.model.InvalidSwitchActionException;
import manager.exception.model.UnsupportedCommandException;
import manager.exception.model.UnsupportedConfigurationException;
import manager.exception.shared.GlobalExceptionHandler;

@WebMvcTest(LightsController.class)
@Import(GlobalExceptionHandler.class)
class LightsControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceControlService deviceControlService;

    @MockitoBean
    private SwitchCommandMapper switchCommandMapper;

    @Test
    void lightAction_validBody_returns200() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(SwitchAction.TURN_ON, null)).thenReturn(cmd);
        when(deviceControlService.exec(eq("light"), eq(cmd)))
                .thenReturn(new CommandResponse(200, "OK"));

        mockMvc.perform(post("/lights/{deviceName}", "light")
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
    void lightAction_missingSwitchAction_returns400() throws Exception {
        mockMvc.perform(post("/lights/{deviceName}", "light")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "brightness": 50
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("switchAction")));
    }

    @Test
    void lightAction_deviceNotFound_returns404() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(any(), any())).thenReturn(cmd);
        when(deviceControlService.exec(eq("missing"), eq(cmd)))
                .thenThrow(new EntityNotFoundException("Device not found with name: missing"));

        mockMvc.perform(post("/lights/{deviceName}", "missing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Device not found with name: missing"));
    }

    @Test
    void lightAction_unsupportedCommand_returns400() throws Exception {
        TurnOn cmd = new TurnOn(Optional.of(50));
        when(switchCommandMapper.toCommand(SwitchAction.TURN_ON, 50)).thenReturn(cmd);
        when(deviceControlService.exec(eq("light"), eq(cmd)))
                .thenThrow(new UnsupportedCommandException(
                        "Device type SIMPLE_LIGHT does not support level switch"));

        mockMvc.perform(post("/lights/{deviceName}", "light")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON",
                                  "brightness": 50
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Device type SIMPLE_LIGHT does not support level switch"));
    }

    @Test
    void lightAction_unsupportedConfiguration_returns400() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(SwitchAction.TURN_ON, null)).thenReturn(cmd);
        when(deviceControlService.exec(eq("light"), eq(cmd)))
                .thenThrow(new UnsupportedConfigurationException(
                        "No encoder registered for EncoderKey[protocol=MEGA_D, deviceType=DIMMABLE_LIGHT]"));

        mockMvc.perform(post("/lights/{deviceName}", "light")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("No encoder registered")));
    }

    @Test
    void lightAction_invalidDeviceCategory_returns400() throws Exception {
        TurnOn cmd = new TurnOn(Optional.empty());
        when(switchCommandMapper.toCommand(SwitchAction.TURN_ON, null)).thenReturn(cmd);
        when(deviceControlService.exec(eq("light"), eq(cmd)))
                .thenThrow(new InvalidDeviceCategoryException(
                        "Device type SIMPLE_LIGHT is not controllable via LIGHT"));

        mockMvc.perform(post("/lights/{deviceName}", "light")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Device type SIMPLE_LIGHT is not controllable via LIGHT"));
    }

    @Test
    void lightAction_invalidSwitchAction_returns400() throws Exception {
        when(switchCommandMapper.toCommand(SwitchAction.TURN_ON, null))
                .thenThrow(new InvalidSwitchActionException("Switch action is invalid: TURN_ON"));

        mockMvc.perform(post("/lights/{deviceName}", "light")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "switchAction": "TURN_ON"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Switch action is invalid: TURN_ON"));
    }
}
