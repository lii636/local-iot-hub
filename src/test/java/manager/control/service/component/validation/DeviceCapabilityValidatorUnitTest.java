package manager.control.service.component.validation;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceCategory;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.exception.model.UnsupportedCommandException;
import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.model.attributes.Protocol;
import manager.support.TestFixtures;

@Tag("unit")
class DeviceCapabilityValidatorUnitTest {

    private DeviceCapabilityValidator validator;

    @BeforeEach
    void setUp() {
        validator = new DeviceCapabilityValidator();
    }

    @Test
    void validate_matchingCategory_allowsSwitchCommands() {
        DeviceControlModel device = TestFixtures.simpleLightControl(1);

        assertThatCode(() -> validator.validate(device, new TurnOff(), DeviceCategory.LIGHT))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(device, new TurnOn(Optional.empty()), DeviceCategory.LIGHT))
                .doesNotThrowAnyException();
    }

    @Test
    void validate_turnOnWithLevel_onSimpleLight_throws() {
        DeviceControlModel device = TestFixtures.simpleLightControl(1);

        assertThatThrownBy(() ->
                validator.validate(device, new TurnOn(Optional.of(50)), DeviceCategory.LIGHT))
                .isInstanceOf(UnsupportedCommandException.class)
                .hasMessageContaining("does not support level");
    }

    @Test
    void validate_turnOnWithLevel_onDimmableLight_allows() {
        DeviceControlModel device = TestFixtures.dimmableLightControl(2);

        assertThatCode(() ->
                validator.validate(device, new TurnOn(Optional.of(50)), DeviceCategory.LIGHT))
                .doesNotThrowAnyException();
    }

    @Test
    void validate_nullPort_throws() {
        DeviceControlModel device = new DeviceControlModel(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                Protocol.MEGA_D,
                DeviceType.SIMPLE_LIGHT,
                null,
                DeviceState.OFF);

        assertThatThrownBy(() ->
                validator.validate(device, new TurnOff(), DeviceCategory.LIGHT))
                .isInstanceOf(UnsupportedConfigurationException.class)
                .hasMessageContaining("no port");
    }
}
