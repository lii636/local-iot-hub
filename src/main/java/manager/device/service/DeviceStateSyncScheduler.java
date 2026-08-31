package manager.device.service;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@AllArgsConstructor
public class DeviceStateSyncScheduler {

    private final DeviceStateSyncService deviceStateSyncService;

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        try {
            deviceStateSyncService.refreshEnabled(false);
        } catch (RuntimeException e) {
            log.warn("Startup state sync failed", e);
        }
    }

    @Scheduled(cron = "0 0 * * * *")
    public void hourly() {
        try {
            deviceStateSyncService.refreshEnabled(false);
        } catch (RuntimeException e) {
            log.warn("Hourly state sync failed", e);
        }
    }
}
