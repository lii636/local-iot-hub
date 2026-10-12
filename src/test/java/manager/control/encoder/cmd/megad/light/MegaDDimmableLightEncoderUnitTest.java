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
class MegaDDimmableLightEncoderUnitTest {

    private MegaDDimmableLightEncoder encoder;
    private DeviceControlModel device;

    @BeforeEach
    void setUp() {
        encoder = new MegaDDimmableLightEncoder();
        device = TestFixtures.dimmableLightControl(2);
    }

    @Test
    void key_isMegaDDimmableLight() {
        assertThat(encoder.key()).isEqualTo(new ControlKey(Protocol.MEGA_D, DeviceType.DIMMABLE_LIGHT));
    }

    @Test
    void encode_turnOnWithLevel_usesPtAndLevelParam() {
        assertThat(encoder.encode(device, new TurnOn(Optional.of(80))))
                .isEqualTo(new MegaDCmdPayload("?pt=2&pwm=80"));
    }

    @Test
    void encode_turnOnAtBounds_usesPtAndLevelParam() {
        assertThat(encoder.encode(device, new TurnOn(Optional.of(0))))
                .isEqualTo(new MegaDCmdPayload("?pt=2&pwm=0"));
        assertThat(encoder.encode(device, new TurnOn(Optional.of(255))))
                .isEqualTo(new MegaDCmdPayload("?pt=2&pwm=255"));
    }

    @Test
    void encode_turnOff_usesPtAndLevelZero() {
        assertThat(encoder.encode(device, new TurnOff()))
                .isEqualTo(new MegaDCmdPayload("?pt=2&pwm=0"));
    }
}
