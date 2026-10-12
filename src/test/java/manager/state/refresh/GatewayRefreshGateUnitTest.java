package manager.state.refresh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.gateway.event.GatewayRefreshClearedEvent;
import manager.infrastructure.executor.AppExecutor;

@Tag("unit")
class GatewayRefreshGateUnitTest {

    private static final UUID GATEWAY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private GatewayRefreshGate gate;
    private ExecutorService asyncPool;

    @BeforeEach
    void setUp() {
        gate = newGate(syncExecutor(), Duration.ofSeconds(10), Duration.ofSeconds(5), Duration.ofSeconds(60));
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
    void trySubmit_failureRegistersBackoff() {
        Runnable failing = () -> {
            throw new RuntimeException("read failed");
        };

        assertThat(gate.trySubmit(GATEWAY_ID, false, failing)).isTrue();
        assertThat(gate.trySubmit(GATEWAY_ID, false, mock(Runnable.class))).isFalse();
    }

    @Test
    void trySubmit_forceBypassesBackoffAfterFailure() {
        Runnable failing = () -> {
            throw new RuntimeException("read failed");
        };
        Runnable task = mock(Runnable.class);

        assertThat(gate.trySubmit(GATEWAY_ID, false, failing)).isTrue();
        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isFalse();
        assertThat(gate.trySubmit(GATEWAY_ID, true, task)).isTrue();

        verify(task).run();
    }

    @Test
    void trySubmit_backoffDoublesThenCapsAtMax() {
        GatewayRefreshGate shortGate = newGate(
                syncExecutor(), Duration.ofSeconds(10), Duration.ofMillis(50), Duration.ofMillis(120));
        Runnable failing = () -> {
            throw new RuntimeException("read failed");
        };

        assertThat(shortGate.trySubmit(GATEWAY_ID, false, failing)).isTrue();
        assertThat(shortGate.trySubmit(GATEWAY_ID, false, mock(Runnable.class))).isFalse();

        awaitPast(Duration.ofMillis(60));
        assertThat(shortGate.trySubmit(GATEWAY_ID, false, failing)).isTrue();
        assertThat(shortGate.trySubmit(GATEWAY_ID, false, mock(Runnable.class))).isFalse();

        awaitPast(Duration.ofMillis(110));
        assertThat(shortGate.trySubmit(GATEWAY_ID, false, failing)).isTrue();
        assertThat(shortGate.trySubmit(GATEWAY_ID, false, mock(Runnable.class))).isFalse();

        awaitPast(Duration.ofMillis(130));
        Runnable success = mock(Runnable.class);
        assertThat(shortGate.trySubmit(GATEWAY_ID, false, success)).isTrue();
        verify(success).run();
    }

    @Test
    void trySubmit_afterBackoffExpiry_allowsSubmit() {
        GatewayRefreshGate shortGate = newGate(
                syncExecutor(), Duration.ofSeconds(10), Duration.ofMillis(40), Duration.ofMillis(40));
        Runnable failing = () -> {
            throw new RuntimeException("read failed");
        };
        Runnable success = mock(Runnable.class);

        assertThat(shortGate.trySubmit(GATEWAY_ID, false, failing)).isTrue();
        assertThat(shortGate.trySubmit(GATEWAY_ID, false, success)).isFalse();

        awaitPast(Duration.ofMillis(50));
        assertThat(shortGate.trySubmit(GATEWAY_ID, false, success)).isTrue();
        verify(success).run();
    }

    @Test
    void evict_clearsCooldownSoNextSubmitRuns() {
        Runnable task = mock(Runnable.class);

        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isTrue();
        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isFalse();

        gate.evict(GATEWAY_ID);

        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isTrue();
        verify(task, times(2)).run();
    }

    @Test
    void onGatewayRefreshCleared_evictsCooldown() {
        Runnable task = mock(Runnable.class);

        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isTrue();
        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isFalse();

        gate.onGatewayRefreshCleared(new GatewayRefreshClearedEvent(GATEWAY_ID));

        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isTrue();
        verify(task, times(2)).run();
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
        AppExecutor asyncExecutor = mock(AppExecutor.class);
        doAnswer(invocation -> {
            asyncPool.execute(invocation.getArgument(0));
            return null;
        }).when(asyncExecutor).execute(any(Runnable.class));
        GatewayRefreshGate asyncGate = newGate(
                asyncExecutor, Duration.ofSeconds(10), Duration.ofSeconds(5), Duration.ofSeconds(60));

        assertThat(asyncGate.trySubmit(GATEWAY_ID, true, blockingTask)).isTrue();
        assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(asyncGate.trySubmit(GATEWAY_ID, true, blockingTask)).isFalse();

        release.countDown();
        asyncPool.shutdown();
        assertThat(asyncPool.awaitTermination(5, TimeUnit.SECONDS)).isTrue();
        assertThat(calls.get()).isEqualTo(1);
    }

    @Test
    void evict_duringInFlight_doesNotReseedSuccessCooldown() throws Exception {
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(1);
        asyncPool = Executors.newSingleThreadExecutor();
        AppExecutor asyncExecutor = mock(AppExecutor.class);
        doAnswer(invocation -> {
            asyncPool.execute(invocation.getArgument(0));
            return null;
        }).when(asyncExecutor).execute(any(Runnable.class));
        GatewayRefreshGate asyncGate = newGate(
                asyncExecutor, Duration.ofSeconds(10), Duration.ofSeconds(5), Duration.ofSeconds(60));

        assertThat(asyncGate.trySubmit(GATEWAY_ID, true, () -> {
            entered.countDown();
            try {
                assertThat(release.await(5, TimeUnit.SECONDS)).isTrue();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                finished.countDown();
            }
        })).isTrue();
        assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();

        asyncGate.evict(GATEWAY_ID);
        assertThat(asyncGate.trySubmit(GATEWAY_ID, true, mock(Runnable.class))).isFalse();

        release.countDown();
        assertThat(finished.await(5, TimeUnit.SECONDS)).isTrue();

        CountDownLatch afterDone = new CountDownLatch(1);
        assertThat(asyncGate.trySubmit(GATEWAY_ID, false, afterDone::countDown)).isTrue();
        assertThat(afterDone.await(5, TimeUnit.SECONDS)).isTrue();

        asyncPool.shutdown();
        assertThat(asyncPool.awaitTermination(5, TimeUnit.SECONDS)).isTrue();
    }

    private static void awaitPast(Duration duration) {
        try {
            Thread.sleep(duration.toMillis() + 20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static GatewayRefreshGate newGate(
            AppExecutor executor, Duration successCooldown, Duration initialBackoff, Duration maxBackoff) {
        return new GatewayRefreshGate(executor, successCooldown, initialBackoff, maxBackoff);
    }

    private static AppExecutor syncExecutor() {
        AppExecutor executor = mock(AppExecutor.class);
        doAnswer(invocation -> {
            ((Runnable) invocation.getArgument(0)).run();
            return null;
        }).when(executor).execute(any(Runnable.class));
        return executor;
    }
}
