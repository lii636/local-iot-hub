package manager.device.refresh.component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.device.model.attributes.DeviceState;
import manager.device.model.entity.DeviceEntity;
import manager.device.service.DeviceLevelService;
import manager.device.service.DeviceStateService;
import manager.gateway.client.status.model.PortReading;

@Slf4j
@Component
@AllArgsConstructor
public class PortReadingApplier {

    private final DeviceStateService deviceStateService;
    private final DeviceLevelService deviceLevelService;

    public void applyAll(List<DeviceEntity> devices, List<PortReading> readings) {
        Map<Integer, DeviceEntity> byPort = indexByPort(devices);
        for (PortReading reading : readings) {
            DeviceEntity device = byPort.get(reading.port());
            if (device == null) {
                continue;
            }
            try {
                applyOne(device, reading);
            } catch (RuntimeException e) {
                log.warn("Failed to apply reading for device {} port {}", device.getId(), reading.port(), e);
            }
        }
    }

    private static Map<Integer, DeviceEntity> indexByPort(List<DeviceEntity> devices) {
        Map<Integer, DeviceEntity> byPort = new HashMap<>();
        for (DeviceEntity device : devices) {
            if (device.getPort() != null) {
                byPort.put(device.getPort(), device);
            }
        }
        return byPort;
    }

    private void applyOne(DeviceEntity device, PortReading reading) {
        boolean supportsLevel = device.getType() != null && device.getType().isSupportsLevel();
        if (supportsLevel) {
            if (reading.pwmLevel() != null) {
                deviceLevelService.applyLevel(device, reading.pwmLevel());
                deviceStateService.setState(device.getId(), stateFromPwm(reading.pwmLevel()));
            } else if (reading.digitalState() != null) {
                deviceStateService.setState(device.getId(), reading.digitalState());
            }
            return;
        }

        if (reading.digitalState() != null) {
            deviceStateService.setState(device.getId(), reading.digitalState());
        } else if (reading.pwmLevel() != null) {
            deviceStateService.setState(device.getId(), stateFromPwm(reading.pwmLevel()));
        }
    }

    private static DeviceState stateFromPwm(int pwmLevel) {
        return pwmLevel > 0 ? DeviceState.ON : DeviceState.OFF;
    }
}
