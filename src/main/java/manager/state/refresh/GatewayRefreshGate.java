package manager.state.refresh;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import manager.gateway.event.GatewayRefreshClearedEvent;
import manager.infrastructure.executor.AppExecutor;

@Slf4j
@Component
public class GatewayRefreshGate {

    private final AppExecutor executor;
    private final Duration successCooldown;
    private final Duration initialBackoff;
    private final Duration maxBackoff;

    private final ConcurrentHashMap<UUID, Object> inFlight = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Instant> lastSuccess = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Instant> backoffUntil = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Duration> backoffDuration = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, AtomicLong> generation = new ConcurrentHashMap<>();

    public GatewayRefreshGate(
            AppExecutor executor,
            @Value("${app.state.refresh.success-cooldown:10s}") Duration successCooldown,
            @Value("${app.state.refresh.initial-backoff:5s}") Duration initialBackoff,
            @Value("${app.state.refresh.max-backoff:60s}") Duration maxBackoff) {
        this.executor = executor;
        this.successCooldown = successCooldown;
        this.initialBackoff = initialBackoff;
        this.maxBackoff = maxBackoff;
    }

    public boolean trySubmit(UUID gatewayId, boolean force, Runnable task) {
        if (!force && (withinSuccessCooldown(gatewayId) || inBackoff(gatewayId))) {
            return false;
        }

        Object placeholder = new Object();
        if (inFlight.putIfAbsent(gatewayId, placeholder) != null) {
            return false;
        }

        long submitGeneration = currentGeneration(gatewayId);
        executor.execute(() -> {
            try {
                if (!force && (withinSuccessCooldown(gatewayId) || inBackoff(gatewayId))) {
                    return;
                }
                task.run();
                if (isCurrentGeneration(gatewayId, submitGeneration)) {
                    lastSuccess.put(gatewayId, Instant.now());
                    backoffUntil.remove(gatewayId);
                    backoffDuration.remove(gatewayId);
                }
            } catch (RuntimeException e) {
                log.warn("Failed to sync gateway {}", gatewayId, e);
                if (isCurrentGeneration(gatewayId, submitGeneration)) {
                    registerBackoff(gatewayId);
                }
            } finally {
                inFlight.remove(gatewayId, placeholder);
            }
        });
        return true;
    }

    public void evict(UUID gatewayId) {
        generation.computeIfAbsent(gatewayId, id -> new AtomicLong()).incrementAndGet();
        lastSuccess.remove(gatewayId);
        backoffUntil.remove(gatewayId);
        backoffDuration.remove(gatewayId);
    }

    @EventListener
    public void onGatewayRefreshCleared(GatewayRefreshClearedEvent event) {
        evict(event.gatewayId());
    }

    private long currentGeneration(UUID gatewayId) {
        return generation.computeIfAbsent(gatewayId, id -> new AtomicLong()).get();
    }

    private boolean isCurrentGeneration(UUID gatewayId, long submitGeneration) {
        return currentGeneration(gatewayId) == submitGeneration;
    }

    private boolean withinSuccessCooldown(UUID gatewayId) {
        Instant successAt = lastSuccess.get(gatewayId);
        if (successAt == null) {
            return false;
        }
        return Duration.between(successAt, Instant.now()).compareTo(successCooldown) < 0;
    }

    private boolean inBackoff(UUID gatewayId) {
        Instant blockedUntil = backoffUntil.get(gatewayId);
        return blockedUntil != null && Instant.now().isBefore(blockedUntil);
    }

    private void registerBackoff(UUID gatewayId) {
        Duration previous = backoffDuration.get(gatewayId);
        Duration next = previous == null ? initialBackoff : previous.multipliedBy(2);
        if (next.compareTo(maxBackoff) > 0) {
            next = maxBackoff;
        }
        backoffDuration.put(gatewayId, next);
        backoffUntil.put(gatewayId, Instant.now().plus(next));
    }
}
