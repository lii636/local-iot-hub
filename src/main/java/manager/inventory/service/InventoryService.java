package manager.inventory.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.mapper.DeviceMapper;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.model.mapper.GatewayMapper;
import manager.gateway.repository.GatewayRepository;
import manager.inventory.model.dto.InventoryDTO;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {

    private final GatewayRepository gatewayRepository;
    private final GatewayMapper gatewayMapper;
    private final DeviceMapper deviceMapper;

    public InventoryDTO findAll() {
        List<GatewayEntity> roots = gatewayRepository.findAllWithDevices();
        List<DeviceEntity> devices = new ArrayList<>();
        for (GatewayEntity gateway : roots) {
            if (gateway.getDevices() != null) {
                devices.addAll(gateway.getDevices());
            }
        }
        return new InventoryDTO(
                gatewayMapper.toDtoList(roots),
                deviceMapper.toDtoList(devices));
    }
}
