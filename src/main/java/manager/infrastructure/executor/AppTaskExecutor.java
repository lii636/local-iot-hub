package manager.infrastructure.executor;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import jakarta.annotation.PreDestroy;

@Component
public class AppTaskExecutor extends ThreadPoolTaskExecutor {

    public AppTaskExecutor() {
        setCorePoolSize(2);
        setMaxPoolSize(4);
        setQueueCapacity(100);
        setThreadNamePrefix("app-");
        initialize();
    }

    @PreDestroy
    void destroyPool() {
        shutdown();
    }
}
