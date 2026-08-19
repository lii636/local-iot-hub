package manager.control.encoder.cmd.megad.light;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.control.encoder.key.EncoderKey;
import manager.control.encoder.payload.MegaDCmdPayload;
import manager.control.model.cmd.Toggle;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.attributes.DeviceType;
import manager.device.model.entity.DeviceEntity;
import manager.gateway.model.attributes.Protocol;
import manager.support.TestFixtures;

class MegaDDimmableLightEncoderTest {

    private MegaDDimmableLightEncoder encoder;
    private DeviceEntity device;

    @BeforeEach
    void setUp() {
        encoder = new MegaDDimmableLightEncoder();
        device = TestFixtures.dimmableLight(2);
    }

    @Test
    void key_isMegaDDimmableLight() {
        assertThat(encoder.key()).isEqualTo(new EncoderKey(Protocol.MEGA_D, DeviceType.DIMMABLE_LIGHT));
    }

    @Test
    void encode_turnOnWithLevel_usesPortStarLevel() {
        assertThat(encoder.encode(device, new TurnOn(Optional.of(80))))
                .isEqualTo(new MegaDCmdPayload("12:*80"));
    }

    @Test
    void encode_turnOff_usesPortStarZero() {
        assertThat(encoder.encode(device, new TurnOff()))
                .isEqualTo(new MegaDCmdPayload("12:*0"));
    }

    @Test
    void encode_emptyTurnOn_throws() {
        assertThatThrownBy(() -> encoder.encode(device, new TurnOn(Optional.empty())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("explicit level");
    }

    @Test
    void encode_toggle_throws() {
        assertThatThrownBy(() -> encoder.encode(device, new Toggle()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Toggle");
    }
}
