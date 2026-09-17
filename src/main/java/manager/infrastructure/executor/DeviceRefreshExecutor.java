package manager.infrastructure.executor;

import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;

@Component
public class DeviceRefreshExecutor implements TaskExecutor {

    private final TaskExecutor delegate;

    public DeviceRefreshExecutor() {
        this(newDefaultPool());
    }

    private DeviceRefreshExecutor(TaskExecutor delegate) {
        this.delegate = delegate;
    }

    public static DeviceRefreshExecutor wrapping(TaskExecutor delegate) {
        return new DeviceRefreshExecutor(delegate);
    }

    @Override
    public void execute(Runnable task) {
        delegate.execute(task);
    }

    @PreDestroy
    void shutdown() {
        if (delegate instanceof ThreadPoolTaskExecutor pool) {
            pool.shutdown();
        }
    }

    private static ThreadPoolTaskExecutor newDefaultPool() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("device-refresh-");
        executor.initialize();
        return executor;
    }
}
