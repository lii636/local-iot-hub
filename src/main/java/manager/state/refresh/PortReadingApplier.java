package manager.state.refresh;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.device.model.DeviceRefreshModel;
import manager.device.model.attributes.DeviceState;
import manager.device.service.DeviceService;
import manager.gateway.client.model.PortDigitalState;
import manager.gateway.client.model.PortReading;

@Slf4j
@Component
@AllArgsConstructor
public class PortReadingApplier {

    private final DeviceService deviceService;

    public void applyAll(List<DeviceRefreshModel> devices, List<PortReading> readings) {
        Map<Integer, DeviceRefreshModel> byPort = indexByPort(devices);
        int attempted = 0;
        int failed = 0;
        for (PortReading reading : readings) {
            DeviceRefreshModel device = byPort.get(reading.port());
            if (device == null) {
                continue;
            }
            attempted++;
            try {
                applyOne(device, reading);
            } catch (RuntimeException e) {
                failed++;
                log.warn("Failed to apply reading for device {} port {}", device.id(), reading.port(), e);
            }
        }
        if (failed > 0) {
            throw new IllegalStateException(
                    "Failed to apply " + failed + " of " + attempted + " port readings");
        }
    }

    private static Map<Integer, DeviceRefreshModel> indexByPort(List<DeviceRefreshModel> devices) {
        Map<Integer, DeviceRefreshModel> byPort = new HashMap<>();
        for (DeviceRefreshModel device : devices) {
            if (device.port() != null) {
                byPort.put(device.port(), device);
            }
        }
        return byPort;
    }

    private void applyOne(DeviceRefreshModel device, PortReading reading) {
        boolean supportsLevel = device.type() != null && Boolean.TRUE.equals(device.type().isSupportsLevel());
        if (supportsLevel) {
            if (reading.level() != null) {
                deviceService.applyLevel(device.id(), reading.level());
                deviceService.setState(device.id(), stateFromLevel(reading.level()));
            } else if (reading.digitalState() != null) {
                deviceService.setState(device.id(), toDeviceState(reading.digitalState()));
            }
            return;
        }

        if (reading.digitalState() != null) {
            deviceService.setState(device.id(), toDeviceState(reading.digitalState()));
        } else if (reading.level() != null) {
            deviceService.setState(device.id(), stateFromLevel(reading.level()));
        }
    }

    private static DeviceState toDeviceState(PortDigitalState digital) {
        return switch (digital) {
            case ON -> DeviceState.ON;
            case OFF -> DeviceState.OFF;
        };
    }

    private static DeviceState stateFromLevel(Integer level) {
        return level > 0 ? DeviceState.ON : DeviceState.OFF;
    }
}
