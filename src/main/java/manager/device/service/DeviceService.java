package manager.device.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.device.model.DeviceControlModel;
import manager.device.model.DeviceRefreshModel;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.dto.DevicePatchDTO;
import manager.device.model.dto.DeviceWriteDTO;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.mapper.DeviceMapper;
import manager.device.repository.DeviceRepository;
import manager.exception.model.ResourceNotFoundException;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.service.GatewayService;

/**
 * Naming: {@code find*} = lists/queries (empty OK);
 * {@code get*} = singular API/model or throw.
 * Parent gateway checks use {@link GatewayService#requireExists}.
 */
@Slf4j
@Service
@AllArgsConstructor
@Transactional
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final GatewayService gatewayService;
    private final DeviceMapper deviceMapper;
    private final DeviceLevelService deviceLevelService;


    public DeviceDTO create(UUID gatewayId, DeviceWriteDTO deviceWriteDTO) throws ResourceNotFoundException {
        gatewayService.requireExists(gatewayId);
        DeviceEntity entity = deviceMapper.toEntity(deviceWriteDTO);
        entity.setGatewayId(gatewayId);
        entity.setState(DeviceState.UNKNOWN);
        DeviceEntity saved = deviceRepository.save(entity);
        DeviceDTO dto = deviceMapper.toDTO(saved);
        log.info("Created device id={} gatewayId={}", dto.getId(), gatewayId);
        return dto;
    }


    public List<DeviceDTO> findAll(UUID gatewayId) throws ResourceNotFoundException {
        gatewayService.requireExists(gatewayId);
        return deviceMapper.toDtoList(deviceRepository.findAllByGatewayId(gatewayId));
    }


    public List<DeviceRefreshModel> findForRefresh(UUID gatewayId) {
        List<DeviceEntity> entities = deviceRepository.findAllByGatewayId(gatewayId);
        List<DeviceRefreshModel> models = new ArrayList<>(entities.size());
        for (DeviceEntity entity : entities) {
            models.add(toRefreshModel(entity));
        }
        return models;
    }


    public DeviceDTO getById(UUID gatewayId, UUID deviceId) throws ResourceNotFoundException {
        gatewayService.requireExists(gatewayId);
        return deviceMapper.toDTO(requireByIdAndGateway(deviceId, gatewayId));
    }


    public DeviceControlModel getForControl(UUID gatewayId, UUID deviceId) throws ResourceNotFoundException {
        gatewayService.requireExists(gatewayId);
        DeviceEntity entity = requireByIdAndGateway(deviceId, gatewayId);
        Protocol protocol = gatewayService.getById(gatewayId).getProtocol();
        return toControlModel(entity, protocol);
    }


    public DeviceDTO updateById(UUID gatewayId, UUID deviceId, DeviceWriteDTO deviceWriteDTO)
            throws ResourceNotFoundException {
        gatewayService.requireExists(gatewayId);
        DeviceEntity entity = requireByIdAndGateway(deviceId, gatewayId);
        DeviceType typeBeforeUpdate = entity.getType();
        deviceMapper.updateEntityFromWriteDto(deviceWriteDTO, entity);
        applyLevelSideEffectsAfterTypeChange(entity, typeBeforeUpdate);
        return deviceMapper.toDTO(deviceRepository.save(entity));
    }


    public DeviceDTO partialUpdateById(UUID gatewayId, UUID deviceId, DevicePatchDTO devicePatchDTO)
            throws ResourceNotFoundException {
        gatewayService.requireExists(gatewayId);
        DeviceEntity entity = requireByIdAndGateway(deviceId, gatewayId);
        DeviceType typeBeforeUpdate = entity.getType();
        deviceMapper.updateEntityFromPatchDto(devicePatchDTO, entity);
        applyLevelSideEffectsAfterTypeChange(entity, typeBeforeUpdate);
        return deviceMapper.toDTO(deviceRepository.save(entity));
    }


    public void delete(UUID gatewayId, UUID deviceId) throws ResourceNotFoundException {
        gatewayService.requireExists(gatewayId);
        if (deviceRepository.deleteOneByIdAndGatewayId(deviceId, gatewayId) == 0) {
            throw new ResourceNotFoundException("Device not found with id: " + deviceId);
        }
        log.info("Deleted device id={} gatewayId={}", deviceId, gatewayId);
    }


    public void setState(UUID deviceId, DeviceState state) throws ResourceNotFoundException {
        DeviceEntity device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with id: " + deviceId));
        device.setState(state);
    }


    public void applyLevel(UUID deviceId, Integer level) throws ResourceNotFoundException {
        deviceLevelService.applyLevel(deviceId, level);
    }


    /**
     * Type changes that affect level support must keep device_level consistent.
     * Losing level support deletes the row; gaining it does not create one (filled by hardware sync later).
     */
    private void applyLevelSideEffectsAfterTypeChange(DeviceEntity device, DeviceType typeBeforeUpdate) {
        boolean supportedLevelBefore = typeBeforeUpdate != null && Boolean.TRUE.equals(typeBeforeUpdate.isSupportsLevel());
        boolean supportsLevelAfter = device.getType() != null && Boolean.TRUE.equals(device.getType().isSupportsLevel());

        if (supportedLevelBefore && !supportsLevelAfter) {
            deviceLevelService.deleteByDeviceId(device.getId());
            device.setDeviceLevel(null);
        }
    }


    private DeviceEntity requireByIdAndGateway(UUID deviceId, UUID gatewayId)
            throws ResourceNotFoundException {
        return deviceRepository.findByIdAndGatewayId(deviceId, gatewayId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with id: " + deviceId));
    }


    private static DeviceControlModel toControlModel(DeviceEntity entity, Protocol protocol) {
        return new DeviceControlModel(
                entity.getId(),
                entity.getGatewayId(),
                protocol,
                entity.getType(),
                entity.getPort(),
                entity.getState());
    }


    private static DeviceRefreshModel toRefreshModel(DeviceEntity entity) {
        return new DeviceRefreshModel(entity.getId(), entity.getPort(), entity.getType());
    }
}
