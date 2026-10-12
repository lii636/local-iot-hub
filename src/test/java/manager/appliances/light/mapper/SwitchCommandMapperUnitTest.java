package manager.appliances.light.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.appliances.light.model.attributes.LightSwitchAction;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;

@Tag("unit")
class SwitchCommandMapperUnitTest {

    private SwitchCommandMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new SwitchCommandMapper();
    }

    @Test
    void toCommand_turnOn_withoutLevel() {
        assertThat(mapper.toCommand(LightSwitchAction.TURN_ON, null))
                .isEqualTo(new TurnOn(Optional.empty()));
    }

    @Test
    void toCommand_turnOn_withLevel() {
        assertThat(mapper.toCommand(LightSwitchAction.TURN_ON, 80))
                .isEqualTo(new TurnOn(Optional.of(80)));
    }

    @Test
    void toCommand_turnOff() {
        assertThat(mapper.toCommand(LightSwitchAction.TURN_OFF, 50))
                .isEqualTo(new TurnOff());
    }
}
