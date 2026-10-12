package manager.gateway.client.status.megad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.gateway.client.dispatcher.GatewayClientDispatcher;
import manager.gateway.client.megad.MegaDPortStateParser;
import manager.gateway.client.model.PortDigitalState;
import manager.gateway.client.model.PortReading;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.HttpResponse;
import manager.support.TestFixtures;

@Tag("unit")
class MegaDGatewayStatusReaderUnitTest {

    private GatewayClientDispatcher gatewayClientDispatcher;
    private MegaDPortStateParser parser;
    private MegaDGatewayStatusReader reader;

    @BeforeEach
    void setUp() {
        gatewayClientDispatcher = mock(GatewayClientDispatcher.class);
        parser = mock(MegaDPortStateParser.class);
        reader = new MegaDGatewayStatusReader(gatewayClientDispatcher, parser);
    }

    @Test
    void protocol_isMegaD() {
        assertThat(reader.protocol()).isEqualTo(Protocol.MEGA_D);
    }

    @Test
    void readStatus_execsStatusAllAndParsesResponse() {
        GatewayConnection gateway = TestFixtures.gatewayConnection();
        HttpResponse response = new HttpResponse(200, "OFF;ON");
        List<PortReading> readings = List.of(PortReading.digital(1, PortDigitalState.ON));
        when(gatewayClientDispatcher.exec(gateway, MegaDCmdPayload.statusAll())).thenReturn(response);
        when(parser.parse(response)).thenReturn(readings);

        assertThat(reader.readStatus(gateway)).isEqualTo(readings);
        verify(gatewayClientDispatcher).exec(gateway, MegaDCmdPayload.statusAll());
        verify(parser).parse(response);
    }

    @Test
    void readStatus_propagatesDispatcherException() {
        GatewayConnection gateway = TestFixtures.gatewayConnection();
        RuntimeException failure = new RuntimeException("timeout");
        when(gatewayClientDispatcher.exec(gateway, MegaDCmdPayload.statusAll())).thenThrow(failure);

        assertThatThrownBy(() -> reader.readStatus(gateway)).isSameAs(failure);
    }
}
