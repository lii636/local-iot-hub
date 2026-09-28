package manager.gateway.controller;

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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import manager.exception.model.ResourceNotFoundException;
import manager.exception.shared.GlobalExceptionHandler;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayWriteDTO;
import manager.gateway.service.GatewayService;
import manager.support.TestFixtures;

@WebMvcTest(GatewayController.class)
@Import(GlobalExceptionHandler.class)
class GatewayControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GatewayService gatewayService;

    @Test
    void getAll_returnsOkWithoutCredentials() throws Exception {
        GatewayDTO view = TestFixtures.gatewayDto();
        when(gatewayService.findAll()).thenReturn(List.of(view));

        mockMvc.perform(get("/gateways"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("gateway"))
                .andExpect(jsonPath("$[0].protocol").value("MEGA_D"))
                .andExpect(jsonPath("$[0].credentialsConfigured").value(true))
                .andExpect(jsonPath("$[0].credentials").doesNotExist());
    }

    @Test
    void getById_returnsOkWithoutCredentials() throws Exception {
        UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(gatewayService.getById(id)).thenReturn(TestFixtures.gatewayDto());

        mockMvc.perform(get("/gateways/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ipAddress").value("10.0.0.1"))
                .andExpect(jsonPath("$.credentials").doesNotExist());
    }

    @Test
    void getById_notFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(gatewayService.getById(id))
                .thenThrow(new ResourceNotFoundException("Gateway not found with id: " + id));

        mockMvc.perform(get("/gateways/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("not_found"))
                .andExpect(jsonPath("$.message").value("Gateway not found with id: " + id))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void create_validBody_returns201WithoutCredentials() throws Exception {
        when(gatewayService.create(any(GatewayWriteDTO.class))).thenReturn(TestFixtures.gatewayDto());

        mockMvc.perform(post("/gateways")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "gateway",
                                  "ipAddress": "10.0.0.1",
                                  "protocol": "MEGA_D",
                                  "credentials": "sec"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("11111111-1111-1111-1111-111111111111"))
                .andExpect(jsonPath("$.credentials").doesNotExist())
                .andExpect(jsonPath("$.credentialsConfigured").value(true));
    }

    @Test
    void create_missingName_returns400() throws Exception {
        mockMvc.perform(post("/gateways")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "ipAddress": "10.0.0.1",
                                  "protocol": "MEGA_D",
                                  "credentials": "sec"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("validation_error"))
                .andExpect(jsonPath("$.message").value(Matchers.containsString("name")));
    }

    @Test
    void create_invalidIp_returns400() throws Exception {
        mockMvc.perform(post("/gateways")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "gateway",
                                  "ipAddress": "not-an-ip",
                                  "protocol": "MEGA_D",
                                  "credentials": "sec"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("ipAddress")));
    }

    @Test
    void create_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/gateways")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ not-json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("bad_request"))
                .andExpect(jsonPath("$.message").value("Malformed request body"));
    }

    @Test
    void create_missingCredentials_returns400() throws Exception {
        mockMvc.perform(post("/gateways")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "gateway",
                                  "ipAddress": "10.0.0.1",
                                  "protocol": "MEGA_D"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("credentials")));
    }

    @Test
    void create_missingProtocol_returns400() throws Exception {
        mockMvc.perform(post("/gateways")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "gateway",
                                  "ipAddress": "10.0.0.1",
                                  "credentials": "sec"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("protocol")));
    }

    @Test
    void create_withClientProvidedId_returns400() throws Exception {
        mockMvc.perform(post("/gateways")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": "11111111-1111-1111-1111-111111111111",
                                  "name": "gateway",
                                  "ipAddress": "10.0.0.1",
                                  "protocol": "MEGA_D",
                                  "credentials": "sec"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("id")));
    }

    @Test
    void put_validBody_returnsOkWithoutCredentials() throws Exception {
        UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(gatewayService.updateById(eq(id), any(GatewayWriteDTO.class)))
                .thenReturn(TestFixtures.gatewayDto());

        mockMvc.perform(put("/gateways/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "gateway",
                                  "ipAddress": "10.0.0.1",
                                  "protocol": "MEGA_D",
                                  "credentials": "sec"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.credentials").doesNotExist())
                .andExpect(jsonPath("$.credentialsConfigured").value(true));
    }

    @Test
    void put_notFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(gatewayService.updateById(eq(id), any(GatewayWriteDTO.class)))
                .thenThrow(new ResourceNotFoundException("Gateway not found with id: " + id));

        mockMvc.perform(put("/gateways/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "gateway",
                                  "ipAddress": "10.0.0.1",
                                  "protocol": "MEGA_D",
                                  "credentials": "sec"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Gateway not found with id: " + id));
    }

    @Test
    void put_invalidIp_returns400() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(put("/gateways/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "gateway",
                                  "ipAddress": "not-an-ip",
                                  "protocol": "MEGA_D",
                                  "credentials": "sec"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("ipAddress")));
    }

    @Test
    void patch_stateUpdatesEnabled_returnsOkWithoutCredentials() throws Exception {
        UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");
        GatewayDTO updated = new GatewayDTO(id, "gateway", "10.0.0.1", Protocol.MEGA_D, true, true);
        when(gatewayService.partialUpdateById(eq(id), any(GatewayPatchDTO.class))).thenReturn(updated);

        mockMvc.perform(patch("/gateways/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "stateUpdatesEnabled": true }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stateUpdatesEnabled").value(true))
                .andExpect(jsonPath("$.credentials").doesNotExist());
    }

    @Test
    void patch_notFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(gatewayService.partialUpdateById(eq(id), any(GatewayPatchDTO.class)))
                .thenThrow(new ResourceNotFoundException("Gateway not found with id: " + id));

        mockMvc.perform(patch("/gateways/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "stateUpdatesEnabled": true }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void patch_invalidIp_returns400() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(patch("/gateways/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "ipAddress": "not-an-ip" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(Matchers.containsString("ipAddress")));
    }

    @Test
    void delete_returns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/gateways/{id}", id))
                .andExpect(status().isNoContent());

        verify(gatewayService).delete(eq(id));
    }

    @Test
    void delete_notFound_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Gateway not found with id: " + id))
                .when(gatewayService).delete(id);

        mockMvc.perform(delete("/gateways/{id}", id))
                .andExpect(status().isNotFound());
    }
}
