package manager.state.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.gateway.service.GatewayService;
import manager.state.refresh.GatewayRefreshGate;
import manager.state.refresh.GatewayRefreshWorker;
import manager.support.TestFixtures;

@Tag("unit")
class GatewayRefreshServiceUnitTest {

    private GatewayService gatewayService;
    private GatewayRefreshGate gate;
    private GatewayRefreshWorker worker;
    private GatewayRefreshService service;

    @BeforeEach
    void setUp() {
        gatewayService = mock(GatewayService.class);
        gate = mock(GatewayRefreshGate.class);
        worker = mock(GatewayRefreshWorker.class);
        service = new GatewayRefreshService(gatewayService, gate, worker);
    }

    @Test
    void requestRefresh_noEnabledGateways_isNoOp() {
        when(gatewayService.findWithStateUpdatesEnabled()).thenReturn(List.of());

        service.requestRefresh(false);

        verify(gate, never()).trySubmit(any(), eq(false), any());
    }

    @Test
    void requestRefresh_submitsEachEnabledGateway() {
        GatewayConnection gatewayA = enabledConnection();
        GatewayConnection gatewayB = new GatewayConnection(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                gatewayA.name(),
                gatewayA.ipAddress(),
                gatewayA.protocol(),
                gatewayA.credentials(),
                true);
        when(gatewayService.findWithStateUpdatesEnabled()).thenReturn(List.of(gatewayA, gatewayB));
        when(gate.trySubmit(any(), eq(false), any())).thenReturn(true);

        service.requestRefresh(false);

        verify(gate).trySubmit(eq(gatewayA.id()), eq(false), any());
        verify(gate).trySubmit(eq(gatewayB.id()), eq(false), any());
    }

    @Test
    void requestRefresh_taskDelegatesToWorker() {
        GatewayConnection gateway = enabledConnection();
        when(gatewayService.findWithStateUpdatesEnabled()).thenReturn(List.of(gateway));
        ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);
        when(gate.trySubmit(eq(gateway.id()), eq(true), taskCaptor.capture())).thenReturn(true);

        service.requestRefresh(true);

        taskCaptor.getValue().run();
        verify(worker).refresh(gateway);
    }

    private GatewayConnection enabledConnection() {
        GatewayConnection base = TestFixtures.gatewayConnection();
        return new GatewayConnection(
                base.id(),
                base.name(),
                base.ipAddress(),
                Protocol.MEGA_D,
                base.credentials(),
                true);
    }
}
