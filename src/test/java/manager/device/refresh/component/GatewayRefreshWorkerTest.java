package manager.device.refresh.component;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.device.model.entity.DeviceEntity;
import manager.device.service.DeviceService;
import manager.gateway.client.status.factory.GatewayStatusReaderFactory;
import manager.gateway.client.status.model.PortReading;
import manager.gateway.model.entity.GatewayEntity;
import manager.support.TestFixtures;

class GatewayRefreshWorkerTest {

    private GatewayStatusReaderFactory statusReaderFactory;
    private DeviceService deviceService;
    private PortReadingApplier applier;
    private GatewayRefreshWorker worker;

    @BeforeEach
    void setUp() {
        statusReaderFactory = org.mockito.Mockito.mock(GatewayStatusReaderFactory.class);
        deviceService = org.mockito.Mockito.mock(DeviceService.class);
        applier = org.mockito.Mockito.mock(PortReadingApplier.class);
        worker = new GatewayRefreshWorker(statusReaderFactory, deviceService, applier);
    }

    @Test
    void refresh_readsHardware_loadsDevices_appliesReadings() {
        GatewayEntity gateway = TestFixtures.gateway();
        gateway.setStateUpdatesEnabled(true);
        List<PortReading> readings = List.of(PortReading.digital(1, manager.device.model.attributes.DeviceState.ON));
        List<DeviceEntity> devices = List.of(TestFixtures.simpleLight(1));
        when(statusReaderFactory.readAll(gateway)).thenReturn(readings);
        when(deviceService.findEntitiesByGatewayId(gateway.getId())).thenReturn(devices);

        worker.refresh(gateway);

        verify(statusReaderFactory).readAll(gateway);
        verify(deviceService).findEntitiesByGatewayId(gateway.getId());
        verify(applier).applyAll(devices, readings);
    }
}
