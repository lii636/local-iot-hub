package manager.state.refresh;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.infrastructure.executor.AppTaskExecutor;

@Slf4j
@Component
@AllArgsConstructor 
public class GatewayRefreshGate {

    private static final Duration SUCCESS_COOLDOWN = Duration.ofSeconds(10);
    private static final Duration INITIAL_BACKOFF = Duration.ofSeconds(5);
    private static final Duration MAX_BACKOFF = Duration.ofSeconds(60);

    private final AppTaskExecutor executor;

    private final ConcurrentHashMap<UUID, Object> inFlight = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Instant> lastSuccess = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Instant> backoffUntil = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Duration> backoffDuration = new ConcurrentHashMap<>();


    public boolean trySubmit(UUID gatewayId, boolean force, Runnable task) {
        if (!force && (withinSuccessCooldown(gatewayId) || inBackoff(gatewayId))) {
            return false;
        }

        Object placeholder = new Object();
        if (inFlight.putIfAbsent(gatewayId, placeholder) != null) {
            return false;
        }

        executor.execute(() -> {
            try {
                if (!force && (withinSuccessCooldown(gatewayId) || inBackoff(gatewayId))) {
                    return;
                }
                task.run();
                lastSuccess.put(gatewayId, Instant.now());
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

    private boolean withinSuccessCooldown(UUID gatewayId) {
        Instant successAt = lastSuccess.get(gatewayId);
        if (successAt == null) {
            return false;
        }
        return Duration.between(successAt, Instant.now()).compareTo(SUCCESS_COOLDOWN) < 0;
    }

    private boolean inBackoff(UUID gatewayId) {
        Instant blockedUntil = backoffUntil.get(gatewayId);
        return blockedUntil != null && Instant.now().isBefore(blockedUntil);
    }

    private void registerBackoff(UUID gatewayId) {
        Duration previous = backoffDuration.get(gatewayId);
        Duration next = previous == null ? INITIAL_BACKOFF : previous.multipliedBy(2);
        if (next.compareTo(MAX_BACKOFF) > 0) {
            next = MAX_BACKOFF;
        }
        backoffDuration.put(gatewayId, next);
        backoffUntil.put(gatewayId, Instant.now().plus(next));
    }
}
