package manager.control.encoder.cmd.megad.light;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.control.key.ControlKey;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceType;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.attributes.Protocol;
import manager.support.TestFixtures;

@Tag("unit")
class MegaDSimpleLightEncoderUnitTest {

    private MegaDSimpleLightEncoder encoder;
    private DeviceControlModel device;

    @BeforeEach
    void setUp() {
        encoder = new MegaDSimpleLightEncoder();
        device = TestFixtures.simpleLightControl(1);
    }

    @Test
    void key_isMegaDSimpleLight() {
        assertThat(encoder.key()).isEqualTo(new ControlKey(Protocol.MEGA_D, DeviceType.SIMPLE_LIGHT));
    }

    @Test
    void encode_turnOff_usesPortZero() {
        assertThat(encoder.encode(device, new TurnOff()))
                .isEqualTo(new MegaDCmdPayload("?cmd=1:0"));
    }

    @Test
    void encode_turnOn_usesPortOne() {
        assertThat(encoder.encode(device, new TurnOn(Optional.empty())))
                .isEqualTo(new MegaDCmdPayload("?cmd=1:1"));
    }
}
