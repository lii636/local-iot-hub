package manager.device.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;
import manager.device.model.attributes.DeviceState;
import manager.device.model.entity.DeviceEntity;
import manager.device.repository.DeviceRepository;
import manager.exception.model.StateUpdatesNotEnabledException;
import manager.gateway.client.status.factory.GatewayStatusReaderFactory;
import manager.gateway.client.status.model.PortReading;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.repository.GatewayRepository;

@Slf4j
@Service
public class DeviceStateSyncService {

    static final Duration TTL = Duration.ofSeconds(10);
    static final Duration INITIAL_BACKOFF = Duration.ofSeconds(5);
    static final Duration MAX_BACKOFF = Duration.ofSeconds(60);

    private final GatewayRepository gatewayRepository;
    private final DeviceRepository deviceRepository;
    private final GatewayStatusReaderFactory statusReaderFactory;
    private final DeviceStateService deviceStateService;
    private final DeviceLevelService deviceLevelService;
    private final Clock clock;

    private final ConcurrentHashMap<UUID, CompletableFuture<Void>> inFlight = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Instant> lastSuccess = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Instant> backoffUntil = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Duration> backoffDuration = new ConcurrentHashMap<>();

    public DeviceStateSyncService(
            GatewayRepository gatewayRepository,
            DeviceRepository deviceRepository,
            GatewayStatusReaderFactory statusReaderFactory,
            DeviceStateService deviceStateService,
            DeviceLevelService deviceLevelService,
            Clock clock) {
        this.gatewayRepository = gatewayRepository;
        this.deviceRepository = deviceRepository;
        this.statusReaderFactory = statusReaderFactory;
        this.deviceStateService = deviceStateService;
        this.deviceLevelService = deviceLevelService;
        this.clock = clock;
    }

    public void refreshAll(boolean force) {
        List<GatewayEntity> enabled = gatewayRepository.findAllByStateUpdatesEnabledTrue();
        if (enabled.isEmpty()) {
            throw new StateUpdatesNotEnabledException(
                    "State updates are not enabled for any gateway");
        }
        enabled.forEach(gateway -> refreshGateway(gateway, force));
    }

    public void refreshEnabled(boolean force) {
        gatewayRepository.findAllByStateUpdatesEnabledTrue()
                .forEach(gateway -> refreshGateway(gateway, force));
    }

    void refreshGateway(GatewayEntity gateway, boolean force) {
        UUID id = gateway.getId();
        CompletableFuture<Void> existing = inFlight.get(id);
        if (existing != null) {
            existing.join();
            return;
        }

        CompletableFuture<Void> started = new CompletableFuture<>();
        CompletableFuture<Void> raced = inFlight.putIfAbsent(id, started);
        if (raced != null) {
            raced.join();
            return;
        }

        try {
            doRefresh(gateway, force);
            started.complete(null);
        } catch (RuntimeException e) {
            log.warn("Failed to sync gateway {}", id, e);
            registerBackoff(id);
            started.complete(null);
        } finally {
            inFlight.remove(id, started);
        }
    }

    private void doRefresh(GatewayEntity gateway, boolean force) {
        UUID id = gateway.getId();
        Instant now = clock.instant();
        if (!force) {
            Instant successAt = lastSuccess.get(id);
            if (successAt != null && Duration.between(successAt, now).compareTo(TTL) < 0) {
                return;
            }
            Instant blockedUntil = backoffUntil.get(id);
            if (blockedUntil != null && now.isBefore(blockedUntil)) {
                return;
            }
        }

        List<PortReading> readings = statusReaderFactory.readAll(gateway);
        applyReadings(gateway.getId(), readings);
        lastSuccess.put(id, clock.instant());
        backoffUntil.remove(id);
        backoffDuration.remove(id);
    }

    private void applyReadings(UUID gatewayId, List<PortReading> readings) {
        List<DeviceEntity> devices = deviceRepository.findAllByGatewayId(gatewayId);
        Map<Integer, DeviceEntity> byPort = new HashMap<>();
        for (DeviceEntity device : devices) {
            if (device.getPort() != null) {
                byPort.put(device.getPort(), device);
            }
        }
        for (PortReading reading : readings) {
            DeviceEntity device = byPort.get(reading.port());
            if (device == null) {
                continue;
            }
            applyReading(device, reading);
        }
    }

    private void applyReading(DeviceEntity device, PortReading reading) {
        boolean supportsLevel = device.getType() != null && device.getType().isSupportsLevel();
        if (supportsLevel) {
            if (reading.pwmLevel() != null) {
                deviceLevelService.applyLevel(device, reading.pwmLevel());
                deviceStateService.setState(
                        device.getId(),
                        reading.pwmLevel() > 0 ? DeviceState.ON : DeviceState.OFF);
            } else if (reading.digitalState() != null) {
                deviceStateService.setState(device.getId(), reading.digitalState());
            }
            return;
        }

        if (reading.digitalState() != null) {
            deviceStateService.setState(device.getId(), reading.digitalState());
        } else if (reading.pwmLevel() != null) {
            deviceStateService.setState(
                    device.getId(),
                    reading.pwmLevel() > 0 ? DeviceState.ON : DeviceState.OFF);
        }
    }

    private void registerBackoff(UUID gatewayId) {
        Duration previous = backoffDuration.get(gatewayId);
        Duration next = previous == null ? INITIAL_BACKOFF : previous.multipliedBy(2);
        if (next.compareTo(MAX_BACKOFF) > 0) {
            next = MAX_BACKOFF;
        }
        backoffDuration.put(gatewayId, next);
        backoffUntil.put(gatewayId, clock.instant().plus(next));
    }
}
