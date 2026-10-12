package manager.gateway.client.status.dispatcher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.model.PortDigitalState;
import manager.gateway.client.model.PortReading;
import manager.gateway.client.status.GatewayStatusReader;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.support.TestFixtures;

@Tag("unit")
class GatewayStatusDispatcherUnitTest {

    @Test
    void readStatus_delegatesToRegisteredReader() {
        GatewayStatusReader megaDReader = mock(GatewayStatusReader.class);
        when(megaDReader.protocol()).thenReturn(Protocol.MEGA_D);

        GatewayConnection gateway = TestFixtures.gatewayConnection();
        List<PortReading> expected = List.of(PortReading.digital(0, PortDigitalState.OFF));
        when(megaDReader.readStatus(gateway)).thenReturn(expected);

        GatewayStatusDispatcher dispatcher = new GatewayStatusDispatcher(List.of(megaDReader));

        assertThat(dispatcher.readStatus(gateway)).isEqualTo(expected);
        verify(megaDReader).readStatus(gateway);
    }

    @Test
    void readStatus_missingProtocol_throwsUnsupportedConfiguration() {
        GatewayStatusDispatcher dispatcher = new GatewayStatusDispatcher(List.of());
        GatewayConnection gateway = TestFixtures.gatewayConnection();

        assertThatThrownBy(() -> dispatcher.readStatus(gateway))
                .isInstanceOf(UnsupportedConfigurationException.class)
                .hasMessageContaining("No status reader registered for");
    }

    @Test
    void constructor_duplicateProtocol_throwsIllegalState() {
        GatewayStatusReader first = mock(GatewayStatusReader.class);
        GatewayStatusReader second = mock(GatewayStatusReader.class);
        when(first.protocol()).thenReturn(Protocol.MEGA_D);
        when(second.protocol()).thenReturn(Protocol.MEGA_D);

        assertThatThrownBy(() -> new GatewayStatusDispatcher(List.of(first, second)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate status reader registered for");
    }
}
