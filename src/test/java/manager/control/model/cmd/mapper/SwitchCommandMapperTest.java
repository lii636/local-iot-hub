package manager.control.model.cmd.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.control.model.cmd.Toggle;
import manager.control.model.cmd.TurnOff;
import manager.control.model.cmd.TurnOn;
import manager.control.model.cmd.attributes.SwitchAction;

class SwitchCommandMapperTest {

    private SwitchCommandMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new SwitchCommandMapper();
    }

    @Test
    void toCommand_turnOn_withoutLevel() {
        assertThat(mapper.toCommand(SwitchAction.TURN_ON, null))
                .isEqualTo(new TurnOn(Optional.empty()));
    }

    @Test
    void toCommand_turnOn_withLevel() {
        assertThat(mapper.toCommand(SwitchAction.TURN_ON, 80))
                .isEqualTo(new TurnOn(Optional.of(80)));
    }

    @Test
    void toCommand_turnOff() {
        assertThat(mapper.toCommand(SwitchAction.TURN_OFF, 50))
                .isEqualTo(new TurnOff());
    }

    @Test
    void toCommand_toggle() {
        assertThat(mapper.toCommand(SwitchAction.TOGGLE, null))
                .isEqualTo(new Toggle());
    }

    @Test
    void toAction_roundTrips() {
        assertThat(mapper.toAction(new TurnOn(Optional.of(10)))).isEqualTo(SwitchAction.TURN_ON);
        assertThat(mapper.toAction(new TurnOff())).isEqualTo(SwitchAction.TURN_OFF);
        assertThat(mapper.toAction(new Toggle())).isEqualTo(SwitchAction.TOGGLE);
    }
}
