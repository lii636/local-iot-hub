package manager.gateway.client.status.factory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.status.GatewayStatusReader;
import manager.gateway.client.status.model.PortReading;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;
import manager.support.TestFixtures;

class GatewayStatusReaderFactoryTest {

    @Test
    void readAll_delegatesToRegisteredReader() {
        GatewayStatusReader megaDReader = mock(GatewayStatusReader.class);
        when(megaDReader.protocol()).thenReturn(Protocol.MEGA_D);

        GatewayEntity gateway = TestFixtures.gateway();
        List<PortReading> expected = List.of(PortReading.level(12, 80));
        when(megaDReader.readAll(gateway)).thenReturn(expected);

        GatewayStatusReaderFactory factory = new GatewayStatusReaderFactory(List.of(megaDReader));

        assertThat(factory.readAll(gateway)).isEqualTo(expected);
        verify(megaDReader).readAll(gateway);
    }

    @Test
    void readAll_missingProtocol_throwsUnsupportedConfiguration() {
        GatewayStatusReaderFactory factory = new GatewayStatusReaderFactory(List.of());
        GatewayEntity gateway = TestFixtures.gateway();

        assertThatThrownBy(() -> factory.readAll(gateway))
                .isInstanceOf(UnsupportedConfigurationException.class)
                .hasMessageContaining("No status reader for protocol");
    }
}
