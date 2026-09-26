package manager.device.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.entity.DeviceLevelEntity;
import manager.device.repository.DeviceLevelRepository;
import manager.device.repository.DeviceRepository;
import manager.exception.model.ResourceNotFoundException;

/**
 * Internal level persistence for {@link DeviceService}. Entity types stay in this package;
 * cross-package callers use {@link DeviceService#applyLevel}.
 */
@Service
@AllArgsConstructor
@Transactional
class DeviceLevelService {

    private final DeviceLevelRepository deviceLevelRepository;
    private final DeviceRepository deviceRepository;

    void applyLevel(UUID deviceId, Integer level) throws ResourceNotFoundException {
        if (level == null) {
            throw new IllegalStateException("level must not be null");
        }
        deviceLevelRepository.findById(deviceId)
                .ifPresentOrElse(
                        existing -> applyLevelFields(existing, level),
                        () -> persistNew(requireDevice(deviceId), level));
    }

    void deleteByDeviceId(UUID deviceId) {
        deviceLevelRepository.deleteOneByDeviceId(deviceId);
    }

    private void persistNew(DeviceEntity device, Integer level) {
        DeviceLevelEntity entity = DeviceLevelEntity.forDevice(managedDevice(device));
        applyLevelFields(entity, level);
        device.setDeviceLevel(entity);
        deviceLevelRepository.save(entity);
    }

    private DeviceEntity requireDevice(UUID deviceId) throws ResourceNotFoundException {
        return deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found with id: " + deviceId));
    }

    private DeviceEntity managedDevice(DeviceEntity device) {
        return deviceRepository.getReferenceById(device.getId());
    }

    private static void applyLevelFields(DeviceLevelEntity entity, Integer level) {
        int value = level;
        entity.setLevel(value);
        if (value > 0) {
            entity.setLastNonZeroLevel(value);
        }
    }
}
