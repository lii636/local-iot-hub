package manager.device.controller;

import static manager.support.SecurityTestSupport.adminBasic;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.dto.DevicePatchDTO;
import manager.device.model.dto.DeviceWriteDTO;
import manager.device.service.DeviceService;
import manager.exception.model.ResourceNotFoundException;
import manager.exception.shared.ErrorResponseWriter;
import manager.exception.shared.GenericExceptionHandler;
import manager.exception.shared.SecurityAuthHandlers;
import manager.infrastructure.security.AdminUserDetailsService;
import manager.infrastructure.security.ApiAuthorizationSpec;
import manager.infrastructure.security.SecurityConfig;
import manager.infrastructure.security.UserMdcFilter;

@WebMvcTest(DeviceController.class)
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
class DeviceControllerWebMvcTest {

    private static final UUID GATEWAY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DEVICE_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeviceService deviceService;

    @Test
    void create_withoutAuth_returns401() throws Exception {
        mockMvc.perform(post("/gateways/{gatewayId}/devices", GATEWAY_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"SIMPLE_LIGHT\", \"name\": \"light\", \"port\": 1, \"room\": \"room\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("unauthorized"));
    }

    @Test
    void create_validBody_returns201() throws Exception {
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
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(DEVICE_ID.toString()))
                .andExpect(jsonPath("$.name").value("light"));
    }

    @Test
    void getAll_returnsOk() throws Exception {
        DeviceDTO dto = new DeviceDTO(
                DEVICE_ID,
                GATEWAY_ID,
                DeviceType.SIMPLE_LIGHT,
                "light",
                11,
                "room",
                DeviceState.UNKNOWN,
                null,
                null);
        when(deviceService.findAll(GATEWAY_ID)).thenReturn(List.of(dto));

        mockMvc.perform(get("/gateways/{gatewayId}/devices", GATEWAY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(DEVICE_ID.toString()))
                .andExpect(jsonPath("$[0].name").value("light"));
    }

    @Test
    void getById_includesLastNonZeroLevel() throws Exception {
        DeviceDTO dto = new DeviceDTO(
                DEVICE_ID,
                GATEWAY_ID,
                DeviceType.DIMMABLE_LIGHT,
                "dimmer",
                12,
                "room",
                DeviceState.ON,
                80,
                80);
        when(deviceService.getById(GATEWAY_ID, DEVICE_ID)).thenReturn(dto);

        mockMvc.perform(get("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, DEVICE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value(80))
                .andExpect(jsonPath("$.lastNonZeroLevel").value(80));
    }

    @Test
    void create_withClientProvidedId_returns400() throws Exception {
        mockMvc.perform(post("/gateways/{gatewayId}/devices", GATEWAY_ID)
                        .with(adminBasic())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\": \"22222222-2222-2222-2222-222222222222\", \"type\": \"SIMPLE_LIGHT\", \"name\": \"light\", \"port\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.message").value(Matchers.containsString("id")));
    }

    @Test
    void create_missingName_returns400() throws Exception {
        mockMvc.perform(post("/gateways/{gatewayId}/devices", GATEWAY_ID)
                        .with(adminBasic())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"SIMPLE_LIGHT\", \"port\": 1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.message").value(Matchers.containsString("name")));
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        when(deviceService.getById(GATEWAY_ID, DEVICE_ID))
                .thenThrow(new ResourceNotFoundException("Device not found with id: " + DEVICE_ID));

        mockMvc.perform(get("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, DEVICE_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("not_found"))
                .andExpect(jsonPath("$.message").value("Device not found with id: " + DEVICE_ID));
    }

    @Test
    void getById_invalidUuid_returns400() throws Exception {
        mockMvc.perform(get("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, "not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("bad_request"))
                .andExpect(jsonPath("$.message").value("Invalid parameter value"));
    }

    @Test
    void put_validBody_returnsOk() throws Exception {
        DeviceDTO updated = new DeviceDTO(
                DEVICE_ID,
                GATEWAY_ID,
                DeviceType.SIMPLE_LIGHT,
                "light",
                11,
                "room",
                DeviceState.UNKNOWN,
                null,
                null);
        when(deviceService.updateById(eq(GATEWAY_ID), eq(DEVICE_ID), any(DeviceWriteDTO.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .with(adminBasic())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"SIMPLE_LIGHT\", \"name\": \"light\", \"port\": 1, \"room\": \"room\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(DEVICE_ID.toString()));
    }

    @Test
    void put_notFound_returns404() throws Exception {
        when(deviceService.updateById(eq(GATEWAY_ID), eq(DEVICE_ID), any(DeviceWriteDTO.class)))
                .thenThrow(new ResourceNotFoundException("Device not found with id: " + DEVICE_ID));

        mockMvc.perform(put("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .with(adminBasic())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\": \"SIMPLE_LIGHT\", \"name\": \"light\", \"port\": 1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void patch_validBody_returnsOk() throws Exception {
        DeviceDTO updated = new DeviceDTO(
                DEVICE_ID,
                GATEWAY_ID,
                DeviceType.SIMPLE_LIGHT,
                "renamed",
                11,
                "room",
                DeviceState.UNKNOWN,
                null,
                null);
        when(deviceService.partialUpdateById(eq(GATEWAY_ID), eq(DEVICE_ID), any(DevicePatchDTO.class)))
                .thenReturn(updated);

        mockMvc.perform(patch("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .with(adminBasic())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"renamed\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("renamed"));
    }

    @Test
    void patch_notFound_returns404() throws Exception {
        when(deviceService.partialUpdateById(eq(GATEWAY_ID), eq(DEVICE_ID), any(DevicePatchDTO.class)))
                .thenThrow(new ResourceNotFoundException("Device not found with id: " + DEVICE_ID));

        mockMvc.perform(patch("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .with(adminBasic())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"renamed\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .with(adminBasic()))
                .andExpect(status().isNoContent());

        verify(deviceService).delete(GATEWAY_ID, DEVICE_ID);
    }

    @Test
    void delete_withoutAuth_returns401() throws Exception {
        mockMvc.perform(delete("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, DEVICE_ID))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("unauthorized"));
    }

    @Test
    void delete_notFound_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Device not found with id: " + DEVICE_ID))
                .when(deviceService).delete(GATEWAY_ID, DEVICE_ID);

        mockMvc.perform(delete("/gateways/{gatewayId}/devices/{deviceId}", GATEWAY_ID, DEVICE_ID)
                        .with(adminBasic()))
                .andExpect(status().isNotFound());
    }
}
