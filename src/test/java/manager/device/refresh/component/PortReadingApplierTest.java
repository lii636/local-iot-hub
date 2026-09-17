package manager.device.refresh.component;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.entity.DeviceEntity;
import manager.device.service.DeviceLevelService;
import manager.device.service.DeviceStateService;
import manager.gateway.client.status.model.PortReading;
import manager.support.TestFixtures;

class PortReadingApplierTest {

    private DeviceStateService deviceStateService;
    private DeviceLevelService deviceLevelService;
    private PortReadingApplier applier;

    @BeforeEach
    void setUp() {
        deviceStateService = org.mockito.Mockito.mock(DeviceStateService.class);
        deviceLevelService = org.mockito.Mockito.mock(DeviceLevelService.class);
        applier = new PortReadingApplier(deviceStateService, deviceLevelService);
    }

    @Test
    void applyAll_appliesLevelToDimmableAndDigitalToSimple() {
        DeviceEntity dimmer = TestFixtures.dimmableLight(2);
        dimmer.setId(UUID.fromString("33333333-3333-3333-3333-333333333333"));
        DeviceEntity simple = TestFixtures.simpleLight(1);

        applier.applyAll(
                List.of(dimmer, simple),
                List.of(
                        PortReading.digital(1, DeviceState.ON),
                        PortReading.level(2, 80)));

        verify(deviceLevelService).applyLevel(dimmer, 80);
        verify(deviceStateService).setState(dimmer.getId(), DeviceState.ON);
        verify(deviceStateService).setState(simple.getId(), DeviceState.ON);
        verify(deviceLevelService, never()).applyLevel(eq(simple), anyInt());
    }

    @Test
    void applyAll_dimmerDigitalOnly_setsStateWithoutLevel() {
        DeviceEntity dimmer = TestFixtures.dimmableLight(2);

        applier.applyAll(
                List.of(dimmer),
                List.of(PortReading.digital(2, DeviceState.OFF)));

        verify(deviceStateService).setState(dimmer.getId(), DeviceState.OFF);
        verify(deviceLevelService, never()).applyLevel(any(), anyInt());
    }

    @Test
    void applyAll_simpleNumeric_setsStateFromPwm() {
        DeviceEntity simple = TestFixtures.simpleLight(1);

        applier.applyAll(
                List.of(simple),
                List.of(PortReading.level(1, 0)));

        verify(deviceStateService).setState(simple.getId(), DeviceState.OFF);
        verify(deviceLevelService, never()).applyLevel(any(), anyInt());
    }

    @Test
    void applyAll_oneDeviceFailure_doesNotAbortGateway() {
        DeviceEntity dimmerA = TestFixtures.dimmableLight(2);
        DeviceEntity dimmerB = TestFixtures.device("dimmer-b", DeviceType.DIMMABLE_LIGHT, 3);
        dimmerB.setId(UUID.fromString("44444444-4444-4444-4444-444444444444"));
        doThrow(new RuntimeException("persist failed")).when(deviceLevelService).applyLevel(dimmerA, 40);

        applier.applyAll(
                List.of(dimmerA, dimmerB),
                List.of(
                        PortReading.level(2, 40),
                        PortReading.level(3, 80)));

        verify(deviceLevelService).applyLevel(dimmerB, 80);
        verify(deviceStateService).setState(dimmerB.getId(), DeviceState.ON);
    }

    @Test
    void applyAll_skipsUnmappedPorts() {
        DeviceEntity simple = TestFixtures.simpleLight(1);

        applier.applyAll(
                List.of(simple),
                List.of(PortReading.digital(9, DeviceState.ON)));

        verify(deviceStateService, never()).setState(any(), any());
    }
}
