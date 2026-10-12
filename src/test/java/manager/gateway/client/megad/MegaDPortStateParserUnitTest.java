package manager.gateway.client.megad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.gateway.client.model.PortDigitalState;
import manager.gateway.client.model.PortReading;
import manager.infrastructure.http.HttpResponse;

@Tag("unit")
class MegaDPortStateParserUnitTest {

    private final MegaDPortStateParser parser = new MegaDPortStateParser();

    @Test
    void parse_onOffAndLevelByIndex() {
        List<PortReading> readings = parser.parse(ok("OFF;ON;128;0"));

        assertThat(readings).containsExactly(
                PortReading.digital(0, PortDigitalState.OFF),
                PortReading.digital(1, PortDigitalState.ON),
                PortReading.level(2, 128),
                PortReading.level(3, 0));
    }

    @Test
    void parse_skipsOnSlashCounterAndSensors() {
        List<PortReading> readings = parser.parse(ok("ON/3;OFF/1;temp:24.5;80"));

        assertThat(readings).containsExactly(PortReading.level(3, 80));
    }

    @Test
    void parse_blankOrNullBody_throws() {
        assertThatThrownBy(() -> parser.parse(ok(null)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("empty");
        assertThatThrownBy(() -> parser.parse(ok("  ")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void parse_nullResponse_throws() {
        assertThatThrownBy(() -> parser.parse(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("missing");
    }

    @Test
    void parse_non2xx_throws() {
        assertThatThrownBy(() -> parser.parse(new HttpResponse(500, "OFF;ON")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("HTTP 500");
        assertThatThrownBy(() -> parser.parse(new HttpResponse(404, "")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("HTTP 404");
    }

    @Test
    void parse_skipsUnknownTokens() {
        List<PortReading> readings = parser.parse(ok("foo;ON"));

        assertThat(readings).containsExactly(PortReading.digital(1, PortDigitalState.ON));
    }

    @Test
    void parse_acceptsLevelBoundsAndSkipsOutOfRange() {
        List<PortReading> readings = parser.parse(ok("0;255;-1;256"));

        assertThat(readings).containsExactly(
                PortReading.level(0, 0),
                PortReading.level(1, 255));
    }

    @Test
    void parse_lowercaseDigital() {
        List<PortReading> readings = parser.parse(ok("off;on"));

        assertThat(readings).containsExactly(
                PortReading.digital(0, PortDigitalState.OFF),
                PortReading.digital(1, PortDigitalState.ON));
    }

    @Test
    void parse_emptySemicolonSlots_keepAbsolutePortIndex() {
        List<PortReading> readings = parser.parse(ok("OFF;;ON"));

        assertThat(readings).containsExactly(
                PortReading.digital(0, PortDigitalState.OFF),
                PortReading.digital(2, PortDigitalState.ON));
    }

    private static HttpResponse ok(String body) {
        return new HttpResponse(200, body);
    }
}
