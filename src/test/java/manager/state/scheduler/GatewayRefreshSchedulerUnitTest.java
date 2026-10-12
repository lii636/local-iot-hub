package manager.state.scheduler;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.state.service.GatewayRefreshService;

@Tag("unit")
class GatewayRefreshSchedulerUnitTest {

    private GatewayRefreshService gatewayRefreshService;
    private GatewayRefreshScheduler scheduler;

    @BeforeEach
    void setUp() {
        gatewayRefreshService = mock(GatewayRefreshService.class);
        scheduler = new GatewayRefreshScheduler(gatewayRefreshService);
    }

    @Test
    void onStartup_requestsRefresh() {
        scheduler.onStartup();

        verify(gatewayRefreshService).requestRefresh(false);
    }

    @Test
    void hourly_requestsRefresh() {
        scheduler.hourly();

        verify(gatewayRefreshService).requestRefresh(false);
    }

    @Test
    void onStartup_containsRuntimeException() {
        doThrow(new RuntimeException("boom")).when(gatewayRefreshService).requestRefresh(false);

        scheduler.onStartup();

        verify(gatewayRefreshService).requestRefresh(false);
    }

    @Test
    void hourly_containsRuntimeException() {
        doThrow(new RuntimeException("boom")).when(gatewayRefreshService).requestRefresh(false);

        scheduler.hourly();

        verify(gatewayRefreshService).requestRefresh(false);
    }
}
