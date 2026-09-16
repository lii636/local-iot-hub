package manager.device.refresh;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import manager.device.refresh.component.GatewayRefreshGate;
import manager.device.refresh.component.GatewayRefreshWorker;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.service.GatewayService;
import manager.support.TestFixtures;

class DeviceStateRefreshServiceTest {

    private GatewayService gatewayService;
    private GatewayRefreshGate gate;
    private GatewayRefreshWorker worker;
    private DeviceStateRefreshService service;

    @BeforeEach
    void setUp() {
        gatewayService = org.mockito.Mockito.mock(GatewayService.class);
        gate = org.mockito.Mockito.mock(GatewayRefreshGate.class);
        worker = org.mockito.Mockito.mock(GatewayRefreshWorker.class);
        service = new DeviceStateRefreshService(gatewayService, gate, worker);
    }

    @Test
    void requestRefresh_noEnabledGateways_isNoOp() {
        when(gatewayService.findWithStateUpdatesEnabled()).thenReturn(List.of());

        service.requestRefresh(false);

        verify(gate, never()).trySubmit(any(), eq(false), any());
    }

    @Test
    void requestRefresh_submitsEachEnabledGateway() {
        GatewayEntity gatewayA = enabledGateway();
        GatewayEntity gatewayB = enabledGateway();
        gatewayB.setId(java.util.UUID.fromString("22222222-2222-2222-2222-222222222222"));
        when(gatewayService.findWithStateUpdatesEnabled()).thenReturn(List.of(gatewayA, gatewayB));
        when(gate.trySubmit(any(), eq(false), any())).thenReturn(true);

        service.requestRefresh(false);

        verify(gate).trySubmit(eq(gatewayA.getId()), eq(false), any());
        verify(gate).trySubmit(eq(gatewayB.getId()), eq(false), any());
    }

    @Test
    void requestRefresh_taskDelegatesToWorker() {
        GatewayEntity gateway = enabledGateway();
        when(gatewayService.findWithStateUpdatesEnabled()).thenReturn(List.of(gateway));
        ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);
        when(gate.trySubmit(eq(gateway.getId()), eq(true), taskCaptor.capture())).thenReturn(true);

        service.requestRefresh(true);

        taskCaptor.getValue().run();
        verify(worker).refresh(gateway);
    }

    private GatewayEntity enabledGateway() {
        GatewayEntity gateway = TestFixtures.gateway();
        gateway.setStateUpdatesEnabled(true);
        return gateway;
    }
}
