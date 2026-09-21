package manager.gateway.client.dispatcher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.GatewayClient;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.CommandResponse;
import manager.support.TestFixtures;

class GatewayClientDispatcherTest {

    @Test
    void exec_delegatesToRegisteredClient() {
        GatewayClient megaDClient = mock(GatewayClient.class);
        when(megaDClient.protocol()).thenReturn(Protocol.MEGA_D);

        GatewayConnection gateway = TestFixtures.gatewayConnection();
        MegaDCmdPayload payload = new MegaDCmdPayload("?cmd=1:2");
        CommandResponse expected = new CommandResponse(200, "OK");
        when(megaDClient.exec(gateway, payload)).thenReturn(expected);

        GatewayClientDispatcher dispatcher = new GatewayClientDispatcher(List.of(megaDClient));

        assertThat(dispatcher.exec(gateway, payload)).isEqualTo(expected);
        verify(megaDClient).exec(gateway, payload);
    }

    @Test
    void exec_missingProtocol_throwsUnsupportedConfiguration() {
        GatewayClientDispatcher dispatcher = new GatewayClientDispatcher(List.of());
        GatewayConnection gateway = TestFixtures.gatewayConnection();

        assertThatThrownBy(() -> dispatcher.exec(gateway, new MegaDCmdPayload("1:1")))
                .isInstanceOf(UnsupportedConfigurationException.class)
                .hasMessageContaining("No gateway client for protocol");
    }
}
