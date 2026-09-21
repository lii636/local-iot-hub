package manager.gateway.client.payload;

public sealed interface EncodedCommand permits MegaDCmdPayload {
    String path();
}
