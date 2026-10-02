package manager.infrastructure.executor;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

@Component
public class AppTaskExecutor extends ThreadPoolTaskExecutor implements AppExecutor {

    @Override
    public void afterPropertiesSet() {
        setCorePoolSize(2);
        setMaxPoolSize(4);
        setQueueCapacity(100);
        setThreadNamePrefix("app-");
        initialize();
    }

    @Override
    public void destroy() {
        shutdown();
    }
}
