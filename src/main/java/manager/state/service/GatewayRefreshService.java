package manager.state.service;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.gateway.model.dto.GatewayConnection;
import manager.gateway.service.GatewayService;
import manager.state.refresh.GatewayRefreshGate;
import manager.state.refresh.GatewayRefreshWorker;

@Slf4j
@Service
@AllArgsConstructor
public class GatewayRefreshService {

    private final GatewayService gatewayService;
    private final GatewayRefreshGate gate;
    private final GatewayRefreshWorker worker;

    public void requestRefresh(boolean force) {
        log.info("Requesting gateway state refresh force={}", force);
        gatewayService.findWithStateUpdatesEnabled()
                .forEach(gateway -> submitGateway(gateway, force));
    }

    private void submitGateway(GatewayConnection gateway, boolean force) {
        boolean submitted = gate.trySubmit(gateway.id(), force, () -> worker.refresh(gateway));
        log.debug("Refresh submit gatewayId={} force={} submitted={}", gateway.id(), force, submitted);
    }
}
