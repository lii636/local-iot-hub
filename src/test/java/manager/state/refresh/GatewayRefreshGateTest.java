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
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.infrastructure.executor.AppExecutor;

class GatewayRefreshGateTest {

    private static final UUID GATEWAY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    private GatewayRefreshGate gate;
    private java.util.concurrent.ExecutorService asyncPool;

    @BeforeEach
    void setUp() {
        gate = newGate(syncExecutor());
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
    void evict_clearsCooldownSoNextSubmitRuns() {
        Runnable task = mock(Runnable.class);

        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isTrue();
        assertThat(gate.trySubmit(GATEWAY_ID, false, task)).isFalse();

        gate.evict(GATEWAY_ID);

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
        GatewayRefreshGate asyncGate = newGate(asyncExecutor);

        assertThat(asyncGate.trySubmit(GATEWAY_ID, true, blockingTask)).isTrue();
        assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(asyncGate.trySubmit(GATEWAY_ID, true, blockingTask)).isFalse();

        release.countDown();
        asyncPool.shutdown();
        assertThat(asyncPool.awaitTermination(5, TimeUnit.SECONDS)).isTrue();
        assertThat(calls.get()).isEqualTo(1);
    }

    private static GatewayRefreshGate newGate(AppExecutor executor) {
        return new GatewayRefreshGate(
                executor,
                Duration.ofSeconds(10),
                Duration.ofSeconds(5),
                Duration.ofSeconds(60));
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
