package manager.gateway.client.status.megad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import manager.control.model.response.CommandResponse;
import manager.device.model.attributes.DeviceState;
import manager.gateway.client.status.model.PortReading;
import manager.gateway.model.entity.GatewayEntity;
import manager.infrastructure.http.HttpExecutor;
import manager.support.TestFixtures;

class MegaDStatusReaderTest {

    @Test
    void readAll_getsCmdAllAndParsesBody() {
        HttpExecutor httpExecutor = mock(HttpExecutor.class);
        MegaDPortStateParser parser = new MegaDPortStateParser();
        MegaDStatusReader reader = new MegaDStatusReader(httpExecutor, parser);

        GatewayEntity gateway = TestFixtures.gateway("10.0.0.1", "sec");
        when(httpExecutor.get("http://10.0.0.1/sec/?cmd=all"))
                .thenReturn(new CommandResponse(200, "ON;128"));

        List<PortReading> readings = reader.readAll(gateway);

        assertThat(reader.protocol()).isEqualTo(manager.gateway.model.attributes.Protocol.MEGA_D);
        assertThat(readings).containsExactly(
                PortReading.digital(0, DeviceState.ON),
                PortReading.level(1, 128));
    }
}
