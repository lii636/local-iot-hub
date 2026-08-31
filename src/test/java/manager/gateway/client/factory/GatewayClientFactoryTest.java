package manager.gateway.client.factory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import manager.control.encoder.payload.MegaDCmdPayload;
import manager.control.model.response.CommandResponse;
import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.GatewayClient;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;
import manager.support.TestFixtures;

class GatewayClientFactoryTest {

    @Test
    void exec_delegatesToRegisteredClient() {
        GatewayClient megaDClient = mock(GatewayClient.class);
        when(megaDClient.protocol()).thenReturn(Protocol.MEGA_D);

        GatewayEntity gateway = TestFixtures.gateway();
        MegaDCmdPayload payload = new MegaDCmdPayload("?cmd=1:2");
        CommandResponse expected = new CommandResponse(200, "OK");
        when(megaDClient.exec(gateway, payload)).thenReturn(expected);

        GatewayClientFactory factory = new GatewayClientFactory(List.of(megaDClient));

        assertThat(factory.exec(gateway, payload)).isEqualTo(expected);
        verify(megaDClient).exec(gateway, payload);
    }

    @Test
    void exec_missingProtocol_throwsUnsupportedConfiguration() {
        GatewayClientFactory factory = new GatewayClientFactory(List.of());
        GatewayEntity gateway = TestFixtures.gateway();

        assertThatThrownBy(() -> factory.exec(gateway, new MegaDCmdPayload("1:1")))
                .isInstanceOf(UnsupportedConfigurationException.class)
                .hasMessageContaining("No gateway client for protocol");
    }
}
