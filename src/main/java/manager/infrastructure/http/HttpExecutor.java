package manager.infrastructure.http;

import manager.control.model.response.CommandResponse;

public interface HttpExecutor {
    CommandResponse get(String url);
} 