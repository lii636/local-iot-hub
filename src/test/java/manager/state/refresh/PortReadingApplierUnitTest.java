package manager.state.refresh;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.device.model.DeviceRefreshModel;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.service.DeviceService;
import manager.gateway.client.model.PortDigitalState;
import manager.gateway.client.model.PortReading;
import manager.support.TestFixtures;

@Tag("unit")
class PortReadingApplierUnitTest {

    private DeviceService deviceService;
    private PortReadingApplier applier;

    @BeforeEach
    void setUp() {
        deviceService = mock(DeviceService.class);
        applier = new PortReadingApplier(deviceService);
    }

    @Test
    void applyAll_appliesLevelToDimmableAndDigitalToSimple() {
        DeviceRefreshModel dimmer = new DeviceRefreshModel(
                UUID.fromString("33333333-3333-3333-3333-333333333333"),
                2,
                DeviceType.DIMMABLE_LIGHT);
        DeviceRefreshModel simple = TestFixtures.refreshModel(DeviceType.SIMPLE_LIGHT, 1);

        applier.applyAll(
                List.of(dimmer, simple),
                List.of(
                        PortReading.digital(1, PortDigitalState.ON),
                        PortReading.level(2, 80)));

        verify(deviceService).applyLevel(dimmer.id(), 80);
        verify(deviceService).setState(dimmer.id(), DeviceState.ON);
        verify(deviceService).setState(simple.id(), DeviceState.ON);
        verify(deviceService, never()).applyLevel(eq(simple.id()), any());
    }

    @Test
    void applyAll_dimmerDigitalOnly_setsStateWithoutLevel() {
        DeviceRefreshModel dimmer = TestFixtures.refreshModel(DeviceType.DIMMABLE_LIGHT, 2);

        applier.applyAll(
                List.of(dimmer),
                List.of(PortReading.digital(2, PortDigitalState.OFF)));

        verify(deviceService).setState(dimmer.id(), DeviceState.OFF);
        verify(deviceService, never()).applyLevel(any(), any());
    }

    @Test
    void applyAll_simpleNumeric_setsStateFromLevel() {
        DeviceRefreshModel simple = TestFixtures.refreshModel(DeviceType.SIMPLE_LIGHT, 1);

        applier.applyAll(
                List.of(simple),
                List.of(PortReading.level(1, 0)));

        verify(deviceService).setState(simple.id(), DeviceState.OFF);
        verify(deviceService, never()).applyLevel(any(), any());
    }

    @Test
    void applyAll_oneDeviceFailure_stillAppliesOthersThenThrows() {
        DeviceRefreshModel dimmerA = TestFixtures.refreshModel(DeviceType.DIMMABLE_LIGHT, 2);
        DeviceRefreshModel dimmerB = new DeviceRefreshModel(
                UUID.fromString("44444444-4444-4444-4444-444444444444"),
                3,
                DeviceType.DIMMABLE_LIGHT);
        doThrow(new RuntimeException("persist failed")).when(deviceService).applyLevel(dimmerA.id(), 40);

        assertThatThrownBy(() -> applier.applyAll(
                        List.of(dimmerA, dimmerB),
                        List.of(
                                PortReading.level(2, 40),
                                PortReading.level(3, 80))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Failed to apply 1 of 2");

        verify(deviceService).applyLevel(dimmerB.id(), 80);
        verify(deviceService).setState(dimmerB.id(), DeviceState.ON);
    }

    @Test
    void applyAll_skipsUnmappedPorts() {
        DeviceRefreshModel simple = TestFixtures.refreshModel(DeviceType.SIMPLE_LIGHT, 1);

        applier.applyAll(
                List.of(simple),
                List.of(PortReading.digital(9, PortDigitalState.ON)));

        verify(deviceService, never()).setState(any(), any());
    }
}
