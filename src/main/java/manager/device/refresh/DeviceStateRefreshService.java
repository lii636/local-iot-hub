package manager.device.refresh;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import manager.device.refresh.component.GatewayRefreshGate;
import manager.device.refresh.component.GatewayRefreshWorker;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.service.GatewayService;

@Service
@AllArgsConstructor
public class DeviceStateRefreshService {

    private final GatewayService gatewayService;
    private final GatewayRefreshGate gate;
    private final GatewayRefreshWorker worker;

    public void requestRefresh(boolean force) {
        gatewayService.findWithStateUpdatesEnabled()
                .forEach(gateway -> submitGateway(gateway, force));
    }

    private void submitGateway(GatewayEntity gateway, boolean force) {
        gate.trySubmit(gateway.getId(), force, () -> worker.refresh(gateway));
    }
}
