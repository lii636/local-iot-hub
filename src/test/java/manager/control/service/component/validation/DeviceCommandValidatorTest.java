package manager.control.service.component.validation;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.control.model.cmd.TurnOn;
import manager.device.model.attributes.DeviceCategory;
import manager.device.model.entity.DeviceEntity;
import manager.support.TestFixtures;

class DeviceCommandValidatorTest {

    private DeviceCapabilityValidator deviceCapabilityValidator;
    private CommandValidatorFactory commandValidatorFactory;
    private DeviceCommandValidator deviceCommandValidator;

    @BeforeEach
    void setUp() {
        deviceCapabilityValidator = mock(DeviceCapabilityValidator.class);
        commandValidatorFactory = mock(CommandValidatorFactory.class);
        deviceCommandValidator = new DeviceCommandValidator(
                deviceCapabilityValidator, commandValidatorFactory);
    }

    @Test
    void validate_runsCapabilityThenProtocolValidators() {
        DeviceEntity device = TestFixtures.simpleLight(1);
        TurnOn cmd = new TurnOn(Optional.empty());

        deviceCommandValidator.validate(device, cmd, DeviceCategory.LIGHT);

        verify(deviceCapabilityValidator).validate(device, cmd, DeviceCategory.LIGHT);
        verify(commandValidatorFactory).validate(device, cmd);
    }
}
