package manager.control.encoder.cmd.megad.light;

import static org.assertj.core.api.Assertions.assertThat;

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

import java.util.Optional;

class MegaDSimpleLightEncoderTest {

    private MegaDSimpleLightEncoder encoder;
    private DeviceEntity device;

    @BeforeEach
    void setUp() {
        encoder = new MegaDSimpleLightEncoder();
        device = TestFixtures.simpleLight(1);
    }

    @Test
    void key_isMegaDSimpleLight() {
        assertThat(encoder.key()).isEqualTo(new EncoderKey(Protocol.MEGA_D, DeviceType.SIMPLE_LIGHT));
    }

    @Test
    void encode_turnOff_usesPortZero() {
        assertThat(encoder.encode(device, new TurnOff()))
                .isEqualTo(new MegaDCmdPayload("11:0"));
    }

    @Test
    void encode_turnOn_usesPortOne() {
        assertThat(encoder.encode(device, new TurnOn(Optional.empty())))
                .isEqualTo(new MegaDCmdPayload("1:1"));
    }

    @Test
    void encode_toggle_usesPortTwo() {
        assertThat(encoder.encode(device, new Toggle()))
                .isEqualTo(new MegaDCmdPayload("1:2"));
    }
}
