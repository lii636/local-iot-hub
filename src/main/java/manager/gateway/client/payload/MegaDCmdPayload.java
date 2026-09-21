package manager.gateway.client.payload;

public record MegaDCmdPayload(String path) implements EncodedCommand {

    public static MegaDCmdPayload statusAll() {
        return new MegaDCmdPayload("?cmd=all");
    }
}
