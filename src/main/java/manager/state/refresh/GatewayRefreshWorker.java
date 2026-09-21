package manager.state.refresh;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import manager.device.model.DeviceRefreshModel;
import manager.device.service.DeviceService;
import manager.gateway.client.dispatcher.GatewayClientDispatcher;
import manager.gateway.client.megad.MegaDPortStateParser;
import manager.gateway.client.model.PortReading;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.dto.GatewayConnection;
import manager.infrastructure.http.CommandResponse;

@Component
@AllArgsConstructor
public class GatewayRefreshWorker {

    private final GatewayClientDispatcher gatewayClientDispatcher;
    private final MegaDPortStateParser parser;
    private final DeviceService deviceService;
    private final PortReadingApplier applier;

    public void refresh(GatewayConnection gateway) {
        CommandResponse response = gatewayClientDispatcher.exec(gateway, MegaDCmdPayload.statusAll());
        List<PortReading> readings = parser.parse(response.body());
        List<DeviceRefreshModel> devices = deviceService.findForRefresh(gateway.id());
        applier.applyAll(devices, readings);
    }
}
