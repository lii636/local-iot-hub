package manager.state.refresh;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import manager.device.model.DeviceRefreshModel;
import manager.device.service.DeviceService;
import manager.gateway.client.model.PortReading;
import manager.gateway.client.status.dispatcher.GatewayStatusDispatcher;
import manager.gateway.model.dto.GatewayConnection;

@Component
@AllArgsConstructor
public class GatewayRefreshWorker {

    private final GatewayStatusDispatcher gatewayStatusDispatcher;
    private final DeviceService deviceService;
    private final PortReadingApplier applier;

    public void refresh(GatewayConnection gateway) {
        List<PortReading> readings = gatewayStatusDispatcher.readStatus(gateway);
        List<DeviceRefreshModel> devices = deviceService.findForRefresh(gateway.id());
        applier.applyAll(devices, readings);
    }
}
