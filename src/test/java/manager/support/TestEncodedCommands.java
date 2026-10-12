package manager.support;

import manager.gateway.client.payload.EncodedCommand;
import manager.gateway.client.payload.MegaDCmdPayload;

/**
 * Opaque encoded-command stubs for protocol-agnostic tests. MegaD is the only
 * concrete payload today; callers should depend on {@link EncodedCommand} only.
 */
public final class TestEncodedCommands {

    private TestEncodedCommands() {
    }

    public static EncodedCommand opaque() {
        return new MegaDCmdPayload("encoded");
    }
}
