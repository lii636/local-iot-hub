package manager.state.refresh;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.device.model.DeviceRefreshModel;
import manager.device.service.DeviceService;
import manager.gateway.client.model.PortReading;
import manager.gateway.client.status.dispatcher.GatewayStatusDispatcher;
import manager.gateway.model.dto.GatewayConnection;

@Slf4j
@Component
@AllArgsConstructor
public class GatewayRefreshWorker {

    private final GatewayStatusDispatcher gatewayStatusDispatcher;
    private final DeviceService deviceService;
    private final PortReadingApplier applier;

    public void refresh(GatewayConnection gateway) {
        log.debug("Refreshing gateway id={}", gateway.id());
        List<PortReading> readings = gatewayStatusDispatcher.readStatus(gateway);
        List<DeviceRefreshModel> devices = deviceService.findForRefresh(gateway.id());
        applier.applyAll(devices, readings);
        log.info("Refreshed gateway id={} readings={} devices={}",
                gateway.id(), readings.size(), devices.size());
    }
}
