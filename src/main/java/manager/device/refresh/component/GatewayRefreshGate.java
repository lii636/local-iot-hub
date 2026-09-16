package manager.device.refresh.component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class GatewayRefreshGate {

    static final Duration TTL = Duration.ofSeconds(10);
    static final Duration INITIAL_BACKOFF = Duration.ofSeconds(5);
    static final Duration MAX_BACKOFF = Duration.ofSeconds(60);

    private final TaskExecutor executor;
    private final Clock clock;

    private final ConcurrentHashMap<UUID, Object> inFlight = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Instant> lastSuccess = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Instant> backoffUntil = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Duration> backoffDuration = new ConcurrentHashMap<>();

    public GatewayRefreshGate(
            @Qualifier("deviceRefreshExecutor") TaskExecutor executor,
            Clock clock) {
        this.executor = executor;
        this.clock = clock;
    }

    public boolean trySubmit(UUID gatewayId, boolean force, Runnable task) {
        if (!force && (withinTtl(gatewayId) || inBackoff(gatewayId))) {
            return false;
        }

        Object placeholder = new Object();
        if (inFlight.putIfAbsent(gatewayId, placeholder) != null) {
            return false;
        }

        executor.execute(() -> {
            try {
                if (!force && (withinTtl(gatewayId) || inBackoff(gatewayId))) {
                    return;
                }
                task.run();
                lastSuccess.put(gatewayId, clock.instant());
                backoffUntil.remove(gatewayId);
                backoffDuration.remove(gatewayId);
            } catch (RuntimeException e) {
                log.warn("Failed to sync gateway {}", gatewayId, e);
                registerBackoff(gatewayId);
            } finally {
                inFlight.remove(gatewayId, placeholder);
            }
        });
        return true;
    }

    private boolean withinTtl(UUID gatewayId) {
        Instant successAt = lastSuccess.get(gatewayId);
        if (successAt == null) {
            return false;
        }
        return Duration.between(successAt, clock.instant()).compareTo(TTL) < 0;
    }

    private boolean inBackoff(UUID gatewayId) {
        Instant blockedUntil = backoffUntil.get(gatewayId);
        return blockedUntil != null && clock.instant().isBefore(blockedUntil);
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
