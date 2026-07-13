package manager.device.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import manager.device.model.attributes.DeviceState;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.dto.DevicePatchDTO;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.mapper.DeviceMapper;
import manager.device.repository.DeviceRepository;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.repository.GatewayRepository;

@Service
@AllArgsConstructor
@Transactional
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final GatewayRepository gatewayRepository;
    private final DeviceMapper deviceMapper;


    public DeviceDTO create(UUID gatewayId, DeviceDTO deviceDTO) throws EntityNotFoundException {
        GatewayEntity gateway = getGateway(gatewayId);
        DeviceEntity entity = deviceMapper.toEntity(deviceDTO);
        entity.setGateway(gateway);
        entity.setState(DeviceState.UNKNOWN);
        return deviceMapper.toDTO(deviceRepository.save(entity));
    }


    public List<DeviceDTO> findAll(UUID gatewayId) throws EntityNotFoundException {
        getGateway(gatewayId);
        return deviceMapper.toDtoList(deviceRepository.findAllByGatewayId(gatewayId));
    }


    public DeviceDTO getById(UUID gatewayId, UUID deviceId) throws EntityNotFoundException {
        DeviceEntity entity = deviceRepository.findByIdAndGatewayId(deviceId, gatewayId)
                .orElseThrow(() -> new EntityNotFoundException("Device not found with id: " + deviceId));
        return deviceMapper.toDTO(entity);
    }


    public DeviceEntity getEntityByName( String deviceName ) throws EntityNotFoundException {
        return deviceRepository.findByName(deviceName)
        .orElseThrow(() -> new EntityNotFoundException("Device not found with name: " + deviceName));
    }


    public DeviceDTO updateById(UUID gatewayId, UUID deviceId, DeviceDTO deviceDTO) throws EntityNotFoundException {
        DeviceEntity entity = deviceRepository.findByIdAndGatewayId(deviceId, gatewayId)
                .orElseThrow(() -> new EntityNotFoundException("Device not found with id: " + deviceId));
        deviceMapper.updateEntityFromDto(deviceDTO, entity);
        return deviceMapper.toDTO(deviceRepository.save(entity));
    }


    public DeviceDTO partialUpdateById(UUID gatewayId, UUID deviceId, DevicePatchDTO devicePatchDTO)
            throws EntityNotFoundException {
        DeviceEntity entity = deviceRepository.findByIdAndGatewayId(deviceId, gatewayId)
                .orElseThrow(() -> new EntityNotFoundException("Device not found with id: " + deviceId));
        deviceMapper.updateEntityFromPatchDto(devicePatchDTO, entity);
        return deviceMapper.toDTO(deviceRepository.save(entity));
    }


    public void delete(UUID gatewayId, UUID deviceId) throws EntityNotFoundException {
        if (!deviceRepository.existsByIdAndGatewayId(deviceId, gatewayId)) {
            throw new EntityNotFoundException("Device not found with id: " + deviceId);
        }
        deviceRepository.deleteById(deviceId);
    }


    private GatewayEntity getGateway(UUID gatewayId) throws EntityNotFoundException {
        return gatewayRepository.findById(gatewayId)
                .orElseThrow(() -> new EntityNotFoundException("Gateway not found with id: " + gatewayId));
    }
}
