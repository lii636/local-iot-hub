package manager.state.scheduler;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.state.service.GatewayRefreshService;

@Slf4j
@Component
@AllArgsConstructor
public class GatewayRefreshScheduler {

    private final GatewayRefreshService gatewayRefreshService;

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        try {
            gatewayRefreshService.requestRefresh(false);
        } catch (RuntimeException e) {
            log.warn("Startup state refresh failed", e);
        }
    }

    @Scheduled(cron = "${app.state.refresh.cron:0 0 * * * *}")
    public void hourly() {
        try {
            gatewayRefreshService.requestRefresh(false);
        } catch (RuntimeException e) {
            log.warn("Hourly state refresh failed", e);
        }
    }
}
