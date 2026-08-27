package manager.control.encoder.cmd.factory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import manager.control.encoder.cmd.megad.light.MegaDDimmableLightEncoder;
import manager.control.encoder.cmd.megad.light.MegaDSimpleLightEncoder;
import manager.control.encoder.payload.MegaDCmdPayload;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.entity.DeviceEntity;
import manager.exception.model.UnsupportedConfigurationException;
import manager.support.TestFixtures;

class CommandEncoderFactoryTest {

    @Test
    void encode_delegatesToRegisteredEncoder() {
        CommandEncoderFactory factory = new CommandEncoderFactory(List.of(new MegaDSimpleLightEncoder()));
        DeviceEntity device = TestFixtures.simpleLight(7);

        assertThat(factory.encode(device, new TurnOff()))
                .isEqualTo(new MegaDCmdPayload("?cmd=7:0"));
    }

    @Test
    void encode_missingKey_throwsUnsupportedConfiguration() {
        CommandEncoderFactory factory = new CommandEncoderFactory(List.of());
        DeviceEntity device = TestFixtures.simpleLight(7);

        assertThatThrownBy(() -> factory.encode(device, new TurnOn(Optional.empty())))
                .isInstanceOf(UnsupportedConfigurationException.class)
                .hasMessageContaining("No encoder registered");
    }

    @Test
    void encode_dimmable_delegatesToDimmableEncoder() {
        CommandEncoderFactory factory = new CommandEncoderFactory(List.of(
                new MegaDSimpleLightEncoder(),
                new MegaDDimmableLightEncoder()));
        DeviceEntity device = TestFixtures.dimmableLight(7);

        assertThat(factory.encode(device, new TurnOn(Optional.of(90))))
                .isEqualTo(new MegaDCmdPayload("?pt=7&pwm=90"));
    }
}
