package manager.device.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.device.model.attributes.DeviceState;
import manager.device.model.entity.DeviceEntity;
import manager.device.repository.DeviceRepository;
import manager.exception.model.StateUpdatesNotEnabledException;
import manager.gateway.client.status.factory.GatewayStatusReaderFactory;
import manager.gateway.client.status.model.PortReading;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.repository.GatewayRepository;
import manager.support.TestFixtures;

class DeviceStateSyncServiceTest {

    private GatewayRepository gatewayRepository;
    private DeviceRepository deviceRepository;
    private GatewayStatusReaderFactory statusReaderFactory;
    private DeviceStateService deviceStateService;
    private DeviceLevelService deviceLevelService;
    private MutableClock clock;
    private DeviceStateSyncService service;

    @BeforeEach
    void setUp() {
        gatewayRepository = org.mockito.Mockito.mock(GatewayRepository.class);
        deviceRepository = org.mockito.Mockito.mock(DeviceRepository.class);
        statusReaderFactory = org.mockito.Mockito.mock(GatewayStatusReaderFactory.class);
        deviceStateService = org.mockito.Mockito.mock(DeviceStateService.class);
        deviceLevelService = org.mockito.Mockito.mock(DeviceLevelService.class);
        clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        service = new DeviceStateSyncService(
                gatewayRepository,
                deviceRepository,
                statusReaderFactory,
                deviceStateService,
                deviceLevelService,
                clock);
    }

    @Test
    void refreshAll_noEnabledGateways_throws() {
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of());

        assertThatThrownBy(() -> service.refreshAll(false))
                .isInstanceOf(StateUpdatesNotEnabledException.class)
                .hasMessageContaining("not enabled");
    }

    @Test
    void refreshEnabled_noEnabledGateways_isNoOp() {
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of());

        service.refreshEnabled(false);

        verify(statusReaderFactory, never()).readAll(any());
    }

    @Test
    void refreshAll_appliesPwmToDimmableAndDigitalToSimple() {
        GatewayEntity gateway = enabledGateway();
        DeviceEntity dimmer = TestFixtures.dimmableLight(2);
        dimmer.setId(java.util.UUID.fromString("33333333-3333-3333-3333-333333333333"));
        DeviceEntity simple = TestFixtures.simpleLight(1);
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of(gateway));
        when(deviceRepository.findAllByGatewayId(gateway.getId())).thenReturn(List.of(dimmer, simple));
        when(statusReaderFactory.readAll(gateway)).thenReturn(List.of(
                PortReading.digital(1, DeviceState.ON),
                PortReading.pwm(2, 80)));

        service.refreshAll(false);

        verify(deviceLevelService).applyLevel(dimmer, 80);
        verify(deviceStateService).setState(dimmer.getId(), DeviceState.ON);
        verify(deviceStateService).setState(simple.getId(), DeviceState.ON);
        verify(deviceLevelService, never()).applyLevel(eq(simple), org.mockito.ArgumentMatchers.anyInt());
    }

    @Test
    void refreshAll_ttlShortCircuitsSecondCall() {
        GatewayEntity gateway = enabledGateway();
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of(gateway));
        when(deviceRepository.findAllByGatewayId(gateway.getId())).thenReturn(List.of());
        when(statusReaderFactory.readAll(gateway)).thenReturn(List.of());

        service.refreshAll(false);
        service.refreshAll(false);

        verify(statusReaderFactory, times(1)).readAll(gateway);
    }

    @Test
    void refreshAll_forceBypassesTtl() {
        GatewayEntity gateway = enabledGateway();
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of(gateway));
        when(deviceRepository.findAllByGatewayId(gateway.getId())).thenReturn(List.of());
        when(statusReaderFactory.readAll(gateway)).thenReturn(List.of());

        service.refreshAll(false);
        service.refreshAll(true);

        verify(statusReaderFactory, times(2)).readAll(gateway);
    }

    @Test
    void refreshAll_afterTtlExpires_readsAgain() {
        GatewayEntity gateway = enabledGateway();
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of(gateway));
        when(deviceRepository.findAllByGatewayId(gateway.getId())).thenReturn(List.of());
        when(statusReaderFactory.readAll(gateway)).thenReturn(List.of());

        service.refreshAll(false);
        clock.advance(Duration.ofSeconds(11));
        service.refreshAll(false);

        verify(statusReaderFactory, times(2)).readAll(gateway);
    }

    @Test
    void refreshGateway_coalesceJoinsInFlight() throws Exception {
        GatewayEntity gateway = enabledGateway();
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger calls = new AtomicInteger();
        when(deviceRepository.findAllByGatewayId(gateway.getId())).thenReturn(List.of());
        when(statusReaderFactory.readAll(gateway)).thenAnswer(invocation -> {
            calls.incrementAndGet();
            entered.countDown();
            assertThat(release.await(5, TimeUnit.SECONDS)).isTrue();
            return List.of();
        });

        Thread first = new Thread(() -> service.refreshGateway(gateway, true));
        Thread second = new Thread(() -> service.refreshGateway(gateway, true));
        first.start();
        assertThat(entered.await(5, TimeUnit.SECONDS)).isTrue();
        second.start();
        Thread.sleep(50);
        release.countDown();
        first.join(5000);
        second.join(5000);

        assertThat(calls.get()).isEqualTo(1);
    }

    @Test
    void apply_dimmerDigitalOnly_setsStateWithoutLevel() {
        GatewayEntity gateway = enabledGateway();
        DeviceEntity dimmer = TestFixtures.dimmableLight(2);
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of(gateway));
        when(deviceRepository.findAllByGatewayId(gateway.getId())).thenReturn(List.of(dimmer));
        when(statusReaderFactory.readAll(gateway)).thenReturn(List.of(
                PortReading.digital(2, DeviceState.OFF)));

        service.refreshAll(false);

        verify(deviceStateService).setState(dimmer.getId(), DeviceState.OFF);
        verify(deviceLevelService, never()).applyLevel(any(), org.mockito.ArgumentMatchers.anyInt());
    }

    @Test
    void apply_simpleNumeric_setsStateFromPwm() {
        GatewayEntity gateway = enabledGateway();
        DeviceEntity simple = TestFixtures.simpleLight(1);
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of(gateway));
        when(deviceRepository.findAllByGatewayId(gateway.getId())).thenReturn(List.of(simple));
        when(statusReaderFactory.readAll(gateway)).thenReturn(List.of(PortReading.pwm(1, 0)));

        service.refreshAll(false);

        verify(deviceStateService).setState(simple.getId(), DeviceState.OFF);
        verify(deviceLevelService, never()).applyLevel(any(), org.mockito.ArgumentMatchers.anyInt());
    }

    @Test
    void apply_skipsUnmappedPorts() {
        GatewayEntity gateway = enabledGateway();
        DeviceEntity simple = TestFixtures.simpleLight(1);
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of(gateway));
        when(deviceRepository.findAllByGatewayId(gateway.getId())).thenReturn(List.of(simple));
        when(statusReaderFactory.readAll(gateway)).thenReturn(List.of(
                PortReading.digital(9, DeviceState.ON)));

        service.refreshAll(false);

        verify(deviceStateService, never()).setState(any(), any());
    }

    private GatewayEntity enabledGateway() {
        GatewayEntity gateway = TestFixtures.gateway();
        gateway.setStateUpdatesEnabled(true);
        return gateway;
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        void advance(Duration duration) {
            instant = instant.plus(duration);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
