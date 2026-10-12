package manager.state.refresh;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.device.model.DeviceRefreshModel;
import manager.device.model.attributes.DeviceType;
import manager.device.service.DeviceService;
import manager.gateway.client.model.PortDigitalState;
import manager.gateway.client.model.PortReading;
import manager.gateway.client.status.dispatcher.GatewayStatusDispatcher;
import manager.gateway.model.dto.GatewayConnection;
import manager.support.TestFixtures;

@Tag("unit")
class GatewayRefreshWorkerUnitTest {

    private GatewayStatusDispatcher gatewayStatusDispatcher;
    private DeviceService deviceService;
    private PortReadingApplier applier;
    private GatewayRefreshWorker worker;

    @BeforeEach
    void setUp() {
        gatewayStatusDispatcher = mock(GatewayStatusDispatcher.class);
        deviceService = mock(DeviceService.class);
        applier = mock(PortReadingApplier.class);
        worker = new GatewayRefreshWorker(gatewayStatusDispatcher, deviceService, applier);
    }

    @Test
    void refresh_readsStatus_loadsDevices_appliesReadings() {
        GatewayConnection gateway = TestFixtures.gatewayConnection();
        List<PortReading> readings = List.of(PortReading.digital(1, PortDigitalState.ON));
        List<DeviceRefreshModel> devices = List.of(TestFixtures.refreshModel(DeviceType.SIMPLE_LIGHT, 1));
        when(gatewayStatusDispatcher.readStatus(gateway)).thenReturn(readings);
        when(deviceService.findForRefresh(gateway.id())).thenReturn(devices);

        worker.refresh(gateway);

        verify(gatewayStatusDispatcher).readStatus(gateway);
        verify(deviceService).findForRefresh(gateway.id());
        verify(applier).applyAll(devices, readings);
    }
}
