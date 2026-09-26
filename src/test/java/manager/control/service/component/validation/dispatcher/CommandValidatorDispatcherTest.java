package manager.control.service.component.validation.dispatcher;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import manager.control.model.cmd.TurnOn;
import manager.control.service.component.validation.megad.MegaDDimmableLightCommandValidator;
import manager.control.service.component.validation.megad.MegaDSimpleLightCommandValidator;
import manager.device.model.DeviceControlModel;
import manager.exception.model.UnsupportedConfigurationException;
import manager.support.TestFixtures;

class CommandValidatorDispatcherTest {

    @Test
    void validate_delegatesToRegisteredValidator() {
        CommandValidatorDispatcher dispatcher = new CommandValidatorDispatcher(List.of(
                new MegaDSimpleLightCommandValidator(),
                new MegaDDimmableLightCommandValidator()));
        DeviceControlModel device = TestFixtures.simpleLightControl(7);

        assertThatCode(() -> dispatcher.validate(device, new TurnOn(Optional.empty())))
                .doesNotThrowAnyException();
    }

    @Test
    void validate_missingKey_throwsUnsupportedConfiguration() {
        CommandValidatorDispatcher dispatcher = new CommandValidatorDispatcher(List.of());
        DeviceControlModel device = TestFixtures.simpleLightControl(7);

        assertThatThrownBy(() -> dispatcher.validate(device, new TurnOn(Optional.empty())))
                .isInstanceOf(UnsupportedConfigurationException.class)
                .hasMessageContaining("No validator registered");
    }
}
