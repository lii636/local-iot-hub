package manager.gateway.client.megad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.control.encoder.payload.EncodedCommand;
import manager.control.encoder.payload.MegaDCmdPayload;
import manager.control.model.response.CommandResponse;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;
import manager.infrastructure.http.HttpExecutor;
import manager.support.TestFixtures;

class MegaDGatewayClientTest {

    private HttpExecutor httpExecutor;
    private MegaDGatewayClient client;

    @BeforeEach
    void setUp() {
        httpExecutor = mock(HttpExecutor.class);
        client = new MegaDGatewayClient(httpExecutor);
    }

    @Test
    void protocol_isMegaD() {
        assertThat(client.protocol()).isEqualTo(Protocol.MEGA_D);
    }

    @Test
    void exec_buildsMegaDUrlAndDelegates() {
        GatewayEntity gateway = TestFixtures.gateway("10.0.0.1", "sec");
        MegaDCmdPayload payload = new MegaDCmdPayload("1:2");
        CommandResponse expected = new CommandResponse(200, "OK");
        when(httpExecutor.get("http://10.0.0.1/sec/?cmd=1:2")).thenReturn(expected);

        assertThat(client.exec(gateway, payload)).isEqualTo(expected);
        verify(httpExecutor).get("http://10.0.0.1/sec/?cmd=1:2");
    }

    @Test
    void exec_nonMegaDPayload_throwsIllegalArgument() {
        GatewayEntity gateway = TestFixtures.gateway();
        EncodedCommand other = mock(EncodedCommand.class);

        assertThatThrownBy(() -> client.exec(gateway, other))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("MegaD client expects MegaDCmdPayload");
    }
}
