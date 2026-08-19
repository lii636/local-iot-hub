package manager.device.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import manager.device.model.attributes.DeviceState;
import manager.device.model.entity.DeviceEntity;
import manager.device.repository.DeviceRepository;

@Service
@AllArgsConstructor
@Transactional
public class DeviceStateService {

    private final DeviceRepository deviceRepository;

    public void setState(UUID deviceId, DeviceState state) {
        DeviceEntity device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new EntityNotFoundException("Device not found with id: " + deviceId));
        device.setState(state);
    }
}
