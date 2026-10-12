package manager.infrastructure.executor;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class AppTaskExecutorUnitTest {

    private AppTaskExecutor executor;

    @AfterEach
    void tearDown() {
        if (executor != null) {
            executor.destroy();
        }
    }

    @Test
    void afterPropertiesSet_configuresPoolAndRunsTask() throws Exception {
        executor = new AppTaskExecutor();
        executor.afterPropertiesSet();

        assertThat(executor.getCorePoolSize()).isEqualTo(2);
        assertThat(executor.getMaxPoolSize()).isEqualTo(4);
        assertThat(executor.getThreadNamePrefix()).isEqualTo("app-");

        CountDownLatch done = new CountDownLatch(1);
        AtomicBoolean ran = new AtomicBoolean(false);
        executor.execute(() -> {
            ran.set(true);
            done.countDown();
        });

        assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
        assertThat(ran.get()).isTrue();

        executor.destroy();
        executor = null;
    }
}
