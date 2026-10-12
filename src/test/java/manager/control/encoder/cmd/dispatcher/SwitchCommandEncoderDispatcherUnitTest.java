package manager.control.encoder.cmd.dispatcher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.control.encoder.cmd.megad.light.MegaDDimmableLightEncoder;
import manager.control.encoder.cmd.megad.light.MegaDSimpleLightEncoder;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.DeviceControlModel;
import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.support.TestFixtures;

@Tag("unit")
class SwitchCommandEncoderDispatcherUnitTest {

    @Test
    void encode_delegatesToRegisteredEncoder() {
        SwitchCommandEncoderDispatcher dispatcher =
                new SwitchCommandEncoderDispatcher(List.of(new MegaDSimpleLightEncoder()));
        DeviceControlModel device = TestFixtures.simpleLightControl(7);

        assertThat(dispatcher.encode(device, new TurnOff()))
                .isEqualTo(new MegaDCmdPayload("?cmd=7:0"));
    }

    @Test
    void encode_missingKey_throwsUnsupportedConfiguration() {
        SwitchCommandEncoderDispatcher dispatcher = new SwitchCommandEncoderDispatcher(List.of());
        DeviceControlModel device = TestFixtures.simpleLightControl(7);

        assertThatThrownBy(() -> dispatcher.encode(device, new TurnOn(Optional.empty())))
                .isInstanceOf(UnsupportedConfigurationException.class)
                .hasMessageContaining("No encoder registered");
    }

    @Test
    void encode_dimmable_delegatesToDimmableEncoder() {
        SwitchCommandEncoderDispatcher dispatcher = new SwitchCommandEncoderDispatcher(List.of(
                new MegaDSimpleLightEncoder(),
                new MegaDDimmableLightEncoder()));
        DeviceControlModel device = TestFixtures.dimmableLightControl(7);

        assertThat(dispatcher.encode(device, new TurnOn(Optional.of(90))))
                .isEqualTo(new MegaDCmdPayload("?pt=7&pwm=90"));
    }

    @Test
    void constructor_duplicateKey_throwsIllegalState() {
        assertThatThrownBy(() -> new SwitchCommandEncoderDispatcher(List.of(
                        new MegaDSimpleLightEncoder(),
                        new MegaDSimpleLightEncoder())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Duplicate encoder registered");
    }
}
