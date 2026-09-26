package manager.gateway.event;

import java.util.UUID;

public record GatewayRefreshClearedEvent(UUID gatewayId) {}
