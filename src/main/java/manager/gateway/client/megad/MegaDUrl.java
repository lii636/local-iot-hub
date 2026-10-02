package manager.gateway.client.megad;

import manager.gateway.model.dto.GatewayConnection;

public final class MegaDUrl {

    private MegaDUrl() {
    }

    public static String of(GatewayConnection gateway, String path) {
        return "http://" + gateway.ipAddress() + "/" + gateway.credentials() + "/" + path;
    }
}
