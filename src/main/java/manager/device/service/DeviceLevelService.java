package manager.device.service;

import java.util.Optional;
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
 * Naming: {@code find*} = soft singular ({@link Optional});
 * {@code get*} = singular or throw.
 */
@Service
@AllArgsConstructor
@Transactional
public class DeviceLevelService {

    private final DeviceLevelRepository deviceLevelRepository;
    private final DeviceRepository deviceRepository;

    public DeviceLevelEntity applyLevel(UUID deviceId, Integer level) throws ResourceNotFoundException {
        if (level == null) {
            throw new IllegalArgumentException("level must not be null");
        }
        return deviceLevelRepository.findById(deviceId)
                .map(existing -> {
                    applyLevelFields(existing, level);
                    return existing;
                })
                .orElseGet(() -> persistNew(requireDevice(deviceId), level));
    }

    public DeviceLevelEntity create(DeviceEntity device) {
        DeviceLevelEntity level = DeviceLevelEntity.forDevice(managedDevice(device));
        device.setDeviceLevel(level);
        return deviceLevelRepository.save(level);
    }

    public void deleteByDeviceId(UUID deviceId) {
        deviceLevelRepository.deleteOneByDeviceId(deviceId);
    }

    public Optional<DeviceLevelEntity> findByDeviceId(UUID deviceId) {
        return deviceLevelRepository.findById(deviceId);
    }

    public DeviceLevelEntity getByDeviceId(UUID deviceId) throws ResourceNotFoundException {
        return deviceLevelRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Missing device_level row for device: " + deviceId));
    }

    private DeviceLevelEntity persistNew(DeviceEntity device, Integer level) {
        DeviceLevelEntity entity = DeviceLevelEntity.forDevice(managedDevice(device));
        applyLevelFields(entity, level);
        device.setDeviceLevel(entity);
        return deviceLevelRepository.save(entity);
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
