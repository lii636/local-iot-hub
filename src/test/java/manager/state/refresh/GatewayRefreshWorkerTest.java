package manager.state.refresh;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.device.model.DeviceRefreshModel;
import manager.device.model.attributes.DeviceType;
import manager.device.service.DeviceService;
import manager.gateway.client.dispatcher.GatewayClientDispatcher;
import manager.gateway.client.megad.MegaDPortStateParser;
import manager.gateway.client.model.PortDigitalState;
import manager.gateway.client.model.PortReading;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.CommandResponse;
import manager.support.TestFixtures;

class GatewayRefreshWorkerTest {

    private GatewayClientDispatcher gatewayClientDispatcher;
    private MegaDPortStateParser parser;
    private DeviceService deviceService;
    private PortReadingApplier applier;
    private GatewayRefreshWorker worker;

    @BeforeEach
    void setUp() {
        gatewayClientDispatcher = org.mockito.Mockito.mock(GatewayClientDispatcher.class);
        parser = org.mockito.Mockito.mock(MegaDPortStateParser.class);
        deviceService = org.mockito.Mockito.mock(DeviceService.class);
        applier = org.mockito.Mockito.mock(PortReadingApplier.class);
        worker = new GatewayRefreshWorker(gatewayClientDispatcher, parser, deviceService, applier);
    }

    @Test
    void refresh_readsHardware_loadsDevices_appliesReadings() {
        GatewayConnection gateway = TestFixtures.gatewayConnection();
        CommandResponse response = new CommandResponse(200, "OFF;ON");
        List<PortReading> readings = List.of(PortReading.digital(1, PortDigitalState.ON));
        List<DeviceRefreshModel> devices = List.of(TestFixtures.refreshModel(DeviceType.SIMPLE_LIGHT, 1));
        when(gatewayClientDispatcher.exec(gateway, MegaDCmdPayload.statusAll())).thenReturn(response);
        when(parser.parse(response.body())).thenReturn(readings);
        when(deviceService.findForRefresh(gateway.id())).thenReturn(devices);

        worker.refresh(gateway);

        verify(gatewayClientDispatcher).exec(gateway, MegaDCmdPayload.statusAll());
        verify(parser).parse(response.body());
        verify(deviceService).findForRefresh(gateway.id());
        verify(applier).applyAll(devices, readings);
    }
}
