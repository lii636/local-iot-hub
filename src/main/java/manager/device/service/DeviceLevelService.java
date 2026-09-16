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

@Service
@AllArgsConstructor
@Transactional
public class DeviceLevelService {

    private final DeviceLevelRepository deviceLevelRepository;
    private final DeviceRepository deviceRepository;

    public DeviceLevelEntity applyLevel(DeviceEntity device, int pwm) {
        return deviceLevelRepository.findById(device.getId())
                .map(existing -> {
                    applyPwm(existing, pwm);
                    return existing;
                })
                .orElseGet(() -> persistNew(device, pwm));
    }

    public DeviceLevelEntity create(DeviceEntity device) {
        DeviceLevelEntity level = DeviceLevelEntity.forDevice(managedDevice(device));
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

    private DeviceLevelEntity persistNew(DeviceEntity device, int pwm) {
        DeviceLevelEntity entity = DeviceLevelEntity.forDevice(managedDevice(device));
        applyPwm(entity, pwm);
        device.setDeviceLevel(entity);
        return deviceLevelRepository.save(entity);
    }

    private DeviceEntity managedDevice(DeviceEntity device) {
        return deviceRepository.getReferenceById(device.getId());
    }

    private static void applyPwm(DeviceLevelEntity entity, int pwm) {
        entity.setLevel(pwm);
        if (pwm > 0) {
            entity.setLastNonZeroLevel(pwm);
        }
    }
}
