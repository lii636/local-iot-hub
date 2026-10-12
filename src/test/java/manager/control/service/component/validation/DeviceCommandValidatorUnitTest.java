package manager.control.service.component.validation;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.control.model.cmd.TurnOn;
import manager.control.service.component.validation.dispatcher.CommandValidatorDispatcher;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceCategory;
import manager.support.TestFixtures;

@Tag("unit")
class DeviceCommandValidatorUnitTest {

    private DeviceCapabilityValidator deviceCapabilityValidator;
    private CommandValidatorDispatcher commandValidatorDispatcher;
    private DeviceCommandValidator deviceCommandValidator;

    @BeforeEach
    void setUp() {
        deviceCapabilityValidator = mock(DeviceCapabilityValidator.class);
        commandValidatorDispatcher = mock(CommandValidatorDispatcher.class);
        deviceCommandValidator = new DeviceCommandValidator(
                deviceCapabilityValidator, commandValidatorDispatcher);
    }

    @Test
    void validate_runsCapabilityThenProtocolValidators() {
        DeviceControlModel device = TestFixtures.simpleLightControl(1);
        TurnOn cmd = new TurnOn(Optional.empty());

        deviceCommandValidator.validate(device, cmd, DeviceCategory.LIGHT);

        verify(deviceCapabilityValidator).validate(device, cmd, DeviceCategory.LIGHT);
        verify(commandValidatorDispatcher).validate(device, cmd);
    }
}
