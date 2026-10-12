package manager.inventory.model.dto;

import java.util.List;

import lombok.Value;
import manager.device.model.dto.DeviceDTO;
import manager.gateway.model.dto.GatewayDTO;

@Value
public class InventoryDTO {
    List<GatewayDTO> gateways;
    List<DeviceDTO> devices;
}
