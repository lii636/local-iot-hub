package manager.infrastructure.http;

public interface HttpExecutor {
    CommandResponse get(String url);
} 