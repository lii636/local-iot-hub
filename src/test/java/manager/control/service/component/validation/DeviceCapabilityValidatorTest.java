package manager.control.service.component.validation;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.control.model.cmd.Toggle;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.attributes.DeviceCategory;
import manager.device.model.entity.DeviceEntity;
import manager.exception.model.UnsupportedCommandException;
import manager.support.TestFixtures;

class DeviceCapabilityValidatorTest {

    private DeviceCapabilityValidator validator;

    @BeforeEach
    void setUp() {
        validator = new DeviceCapabilityValidator();
    }

    @Test
    void validate_matchingCategory_allowsSwitchCommands() {
        DeviceEntity device = TestFixtures.simpleLight(1);

        assertThatCode(() -> validator.validate(device, new Toggle(), DeviceCategory.LIGHT))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(device, new TurnOff(), DeviceCategory.LIGHT))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(device, new TurnOn(Optional.empty()), DeviceCategory.LIGHT))
                .doesNotThrowAnyException();
    }

    @Test
    void validate_turnOnWithLevel_onSimpleLight_throws() {
        DeviceEntity device = TestFixtures.simpleLight(1);

        assertThatThrownBy(() ->
                validator.validate(device, new TurnOn(Optional.of(50)), DeviceCategory.LIGHT))
                .isInstanceOf(UnsupportedCommandException.class)
                .hasMessageContaining("does not support level");
    }

    @Test
    void validate_turnOnWithLevel_onDimmableLight_allows() {
        DeviceEntity device = TestFixtures.dimmableLight(2);

        assertThatCode(() ->
                validator.validate(device, new TurnOn(Optional.of(50)), DeviceCategory.LIGHT))
                .doesNotThrowAnyException();
    }
}
