package manager.device.refresh.component;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.task.SyncTaskExecutor;

import manager.infrastructure.executor.DeviceRefreshExecutor;

class GatewayRefreshGateTest {

    private static final UUID GATEWAY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private MutableClock clock;
    private GatewayRefreshGate gate;
    private java.util.concurrent.ExecutorService asyncPool;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        gate = new GatewayRefreshGate(DeviceRefreshExecutor.wrapping(new SyncTaskExecutor()), clock);
    }

    @AfterEach
    void tearDown() {
        if (asyncPool != null) {
            asyncPool.shutdownNow();
        }
    }

    @Test
    void trySubmit_runsTask() {
        Runnable task = mock(Runnable.class);

        assertThat(gate.trySubmit(GATEWAY_ID, true, task)).isTrue();

        verify(task).run();
    }

    @Test
    void trySubmit_ttlShortCircuitsSecondSubmit() {
        Runnable task = mock(Runnable.class);

        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isTrue();
        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isFalse();

        verify(task, times(1)).run();
    }

    @Test
    void trySubmit_forceBypassesTtl() {
        Runnable task = mock(Runnable.class);

        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isTrue();
        assertThat(gate.trySubmit(GATEWAY_ID, true, task)).isTrue();

        verify(task, times(2)).run();
    }

    @Test
    void trySubmit_afterTtlExpires_runsAgain() {
        Runnable task = mock(Runnable.class);

        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isTrue();
        clock.advance(Duration.ofSeconds(11));
        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isTrue();

        verify(task, times(2)).run();
    }

    @Test
    void trySubmit_failureRegistersBackoff() {
        Runnable failing = () -> {
            throw new RuntimeException("read failed");
        };

        assertThat(gate.trySubmit(GATEWAY_ID, false, failing)).isTrue();
        assertThat(gate.trySubmit(GATEWAY_ID, false, mock(Runnable.class))).isFalse();
    }

    @Test
    void trySubmit_duplicateSubmitWhileInFlight_isDropped() throws Exception {
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger calls = new AtomicInteger();
        Runnable blockingTask = () -> {
            calls.incrementAndGet();
            entered.countDown();
            try {
                assertThat(release.await(5, TimeUnit.SECONDS)).isTrue();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        asyncPool = Executors.newSingleThreadExecutor();
        GatewayRefreshGate asyncGate = new GatewayRefreshGate(
                DeviceRefreshExecutor.wrapping(asyncPool::execute), clock);

        assertThat(asyncGate.trySubmit(GATEWAY_ID, true, blockingTask)).isTrue();
        assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(asyncGate.trySubmit(GATEWAY_ID, true, blockingTask)).isFalse();

        release.countDown();
        asyncPool.shutdown();
        assertThat(asyncPool.awaitTermination(5, TimeUnit.SECONDS)).isTrue();

        assertThat(calls.get()).isEqualTo(1);
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        void advance(Duration duration) {
            instant = instant.plus(duration);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }

}
