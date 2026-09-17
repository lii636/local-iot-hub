package manager.gateway.client.status.megad;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import manager.device.model.attributes.DeviceState;
import manager.gateway.client.status.model.PortReading;

class MegaDPortStateParserTest {

    private final MegaDPortStateParser parser = new MegaDPortStateParser();

    @Test
    void parse_onOffAndPwmByIndex() {
        List<PortReading> readings = parser.parse("OFF;ON;128;0");

        assertThat(readings).containsExactly(
                PortReading.digital(0, DeviceState.OFF),
                PortReading.digital(1, DeviceState.ON),
                PortReading.level(2, 128),
                PortReading.level(3, 0));
    }

    @Test
    void parse_skipsOnSlashCounterAndSensors() {
        List<PortReading> readings = parser.parse("ON/3;OFF/1;temp:24.5;80");

        assertThat(readings).containsExactly(PortReading.level(3, 80));
    }

    @Test
    void parse_blankOrNull_returnsEmpty() {
        assertThat(parser.parse(null)).isEmpty();
        assertThat(parser.parse("  ")).isEmpty();
    }

    @Test
    void parse_skipsUnknownTokens() {
        List<PortReading> readings = parser.parse("foo;ON");

        assertThat(readings).containsExactly(PortReading.digital(1, DeviceState.ON));
    }
}
