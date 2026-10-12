package manager.inventory.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.dto.DeviceDTO;
import manager.exception.shared.ErrorResponseWriter;
import manager.exception.shared.GenericExceptionHandler;
import manager.exception.shared.SecurityAuthHandlers;
import manager.gateway.model.dto.GatewayDTO;
import manager.infrastructure.security.AdminUserDetailsService;
import manager.infrastructure.security.ApiAuthorizationSpec;
import manager.infrastructure.security.SecurityConfig;
import manager.infrastructure.security.UserMdcFilter;
import manager.inventory.model.dto.InventoryDTO;
import manager.inventory.service.InventoryService;
import manager.support.TestFixtures;

@WebMvcTest(InventoryController.class)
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
class InventoryControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryService inventoryService;

    @Test
    void getInventory_returnsOkWithoutCredentials() throws Exception {
        GatewayDTO gateway = TestFixtures.gatewayDto();
        UUID deviceId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        DeviceDTO device = new DeviceDTO(
                deviceId,
                gateway.getId(),
                DeviceType.DIMMABLE_LIGHT,
                "dimmer",
                12,
                "room",
                DeviceState.ON,
                40,
                80);
        when(inventoryService.findAll()).thenReturn(new InventoryDTO(List.of(gateway), List.of(device)));

        mockMvc.perform(get("/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gateways[0].name").value("gateway"))
                .andExpect(jsonPath("$.gateways[0].credentials").doesNotExist())
                .andExpect(jsonPath("$.devices[0].name").value("dimmer"))
                .andExpect(jsonPath("$.devices[0].gatewayId").value(gateway.getId().toString()))
                .andExpect(jsonPath("$.devices[0].level").value(40))
                .andExpect(jsonPath("$.devices[0].lastNonZeroLevel").value(80));
    }
}
