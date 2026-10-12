package manager.gateway.client.dispatcher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.GatewayClient;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.HttpResponse;
import manager.support.TestFixtures;

@Tag("unit")
class GatewayClientDispatcherUnitTest {

    @Test
    void exec_delegatesToRegisteredClient() {
        GatewayClient megaDClient = mock(GatewayClient.class);
        when(megaDClient.protocol()).thenReturn(Protocol.MEGA_D);

        GatewayConnection gateway = TestFixtures.gatewayConnection();
        MegaDCmdPayload payload = new MegaDCmdPayload("?cmd=1:2");
        HttpResponse expected = new HttpResponse(200, "OK");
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
                .hasMessageContaining("No gateway client registered for");
    }

    @Test
    void constructor_duplicateProtocol_throwsIllegalState() {
        GatewayClient first = mock(GatewayClient.class);
        GatewayClient second = mock(GatewayClient.class);
        when(first.protocol()).thenReturn(Protocol.MEGA_D);
        when(second.protocol()).thenReturn(Protocol.MEGA_D);

        assertThatThrownBy(() -> new GatewayClientDispatcher(List.of(first, second)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate gateway client registered for");
    }
}
