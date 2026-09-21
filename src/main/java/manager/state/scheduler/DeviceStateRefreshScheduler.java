package manager.state.scheduler;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.state.service.DeviceStateRefreshService;

@Slf4j
@Component
@AllArgsConstructor
public class DeviceStateRefreshScheduler {

    private final DeviceStateRefreshService deviceStateRefreshService;

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        try {
            deviceStateRefreshService.requestRefresh(false);
        } catch (RuntimeException e) {
            log.warn("Startup state refresh failed", e);
        }
    }

    @Scheduled(cron = "0 0 * * * *")
    public void hourly() {
        try {
            deviceStateRefreshService.requestRefresh(false);
        } catch (RuntimeException e) {
            log.warn("Hourly state refresh failed", e);
        }
    }
}
