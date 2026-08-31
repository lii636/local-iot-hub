package manager.device.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.entity.DeviceLevelEntity;
import manager.device.repository.DeviceLevelRepository;

@Service
@AllArgsConstructor
@Transactional
public class DeviceLevelService {

    private final DeviceLevelRepository deviceLevelRepository;

    public DeviceLevelEntity applyLevel(DeviceEntity device, int pwm) {
        DeviceLevelEntity entity = device.getDeviceLevel();
        if (entity == null) {
            entity = deviceLevelRepository.findById(device.getId())
                    .orElseGet(() -> DeviceLevelEntity.forDevice(device));
            device.setDeviceLevel(entity);
        }
        entity.setLevel(pwm);
        if (pwm > 0) {
            entity.setLastNonZeroLevel(pwm);
        }
        return deviceLevelRepository.save(entity);
    }

    public DeviceLevelEntity create(DeviceEntity device) {
        DeviceLevelEntity level = DeviceLevelEntity.forDevice(device);
        device.setDeviceLevel(level);
        return deviceLevelRepository.save(level);
    }

    public void deleteByDeviceId(UUID deviceId) {
        if (deviceLevelRepository.existsById(deviceId)) {
            deviceLevelRepository.deleteById(deviceId);
        }
    }

    public Optional<DeviceLevelEntity> findByDeviceId(UUID deviceId) {
        return deviceLevelRepository.findById(deviceId);
    }

    public DeviceLevelEntity getByDeviceId(UUID deviceId) {
        return deviceLevelRepository.findById(deviceId)
                .orElseThrow(() -> new IllegalStateException(
                        "Missing device_level row for device: " + deviceId));
    }
}
