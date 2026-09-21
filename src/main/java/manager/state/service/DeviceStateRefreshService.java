package manager.state.service;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import manager.gateway.model.dto.GatewayConnection;
import manager.gateway.service.GatewayService;
import manager.state.refresh.GatewayRefreshGate;
import manager.state.refresh.GatewayRefreshWorker;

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

    private void submitGateway(GatewayConnection gateway, boolean force) {
        gate.trySubmit(gateway.id(), force, () -> worker.refresh(gateway));
    }
}
