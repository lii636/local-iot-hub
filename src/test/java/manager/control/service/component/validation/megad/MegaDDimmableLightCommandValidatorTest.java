package manager.control.service.component.validation.megad;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.control.model.cmd.Toggle;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.device.model.entity.DeviceEntity;
import manager.exception.model.UnsupportedCommandException;
import manager.support.TestFixtures;

class MegaDDimmableLightCommandValidatorTest {

    private MegaDDimmableLightCommandValidator validator;
    private DeviceEntity device;

    @BeforeEach
    void setUp() {
        validator = new MegaDDimmableLightCommandValidator();
        device = TestFixtures.dimmableLight(2);
    }

    @Test
    void validate_turnOnWithLevel_inRange_allows() {
        assertThatCode(() -> validator.validate(device, new TurnOn(Optional.of(50))))
                .doesNotThrowAnyException();
    }

    @Test
    void validate_turnOnWithLevel_outOfRange_throws() {
        assertThatThrownBy(() -> validator.validate(device, new TurnOn(Optional.of(256))))
                .isInstanceOf(UnsupportedCommandException.class)
                .hasMessageContaining("between");

        assertThatThrownBy(() -> validator.validate(device, new TurnOn(Optional.of(-1))))
                .isInstanceOf(UnsupportedCommandException.class)
                .hasMessageContaining("between");
    }

    @Test
    void validate_turnOnWithoutLevel_throws() {
        assertThatThrownBy(() -> validator.validate(device, new TurnOn(Optional.empty())))
                .isInstanceOf(UnsupportedCommandException.class)
                .hasMessageContaining("without level");
    }

    @Test
    void validate_toggle_throws() {
        assertThatThrownBy(() -> validator.validate(device, new Toggle()))
                .isInstanceOf(UnsupportedCommandException.class)
                .hasMessageContaining("Toggle");
    }

    @Test
    void validate_turnOff_allows() {
        assertThatCode(() -> validator.validate(device, new TurnOff()))
                .doesNotThrowAnyException();
    }
}
