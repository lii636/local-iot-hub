package manager.inventory.model.dto;

import java.util.List;

import manager.device.model.dto.DeviceDTO;
import manager.gateway.model.dto.GatewayDTO;

public record InventoryDTO(
        List<GatewayDTO> gateways,
        List<DeviceDTO> devices
) {}
