package manager.gateway.client.megad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.HttpExecutor;
import manager.infrastructure.http.HttpResponse;
import manager.support.TestFixtures;

@Tag("unit")
class MegaDGatewayClientUnitTest {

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
        GatewayConnection gateway = TestFixtures.gatewayConnection("10.0.0.1", "sec");
        MegaDCmdPayload payload = new MegaDCmdPayload("?cmd=1:2");
        HttpResponse expected = new HttpResponse(200, "OK");
        when(httpExecutor.get("http://10.0.0.1/sec/?cmd=1:2")).thenReturn(expected);

        assertThat(client.exec(gateway, payload)).isEqualTo(expected);
        verify(httpExecutor).get("http://10.0.0.1/sec/?cmd=1:2");
    }

    @Test
    void exec_statusAll_buildsCmdAllUrl() {
        GatewayConnection gateway = TestFixtures.gatewayConnection("10.0.0.1", "sec");
        HttpResponse expected = new HttpResponse(200, "OFF;ON");
        when(httpExecutor.get("http://10.0.0.1/sec/?cmd=all")).thenReturn(expected);

        assertThat(client.exec(gateway, MegaDCmdPayload.statusAll())).isEqualTo(expected);
        verify(httpExecutor).get("http://10.0.0.1/sec/?cmd=all");
    }

    @Test
    void exec_propagatesExecutorException() {
        GatewayConnection gateway = TestFixtures.gatewayConnection("10.0.0.1", "sec");
        MegaDCmdPayload payload = new MegaDCmdPayload("?cmd=1:2");
        RuntimeException failure = new RuntimeException("connection reset");
        when(httpExecutor.get("http://10.0.0.1/sec/?cmd=1:2")).thenThrow(failure);

        assertThatThrownBy(() -> client.exec(gateway, payload)).isSameAs(failure);
    }
}
