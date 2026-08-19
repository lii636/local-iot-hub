package manager.device.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.device.model.attributes.DeviceState;
import manager.device.model.entity.DeviceEntity;
import manager.device.repository.DeviceRepository;
import manager.support.TestFixtures;

class DeviceStateServiceTest {

    private DeviceRepository deviceRepository;
    private DeviceStateService service;

    @BeforeEach
    void setUp() {
        deviceRepository = mock(DeviceRepository.class);
        service = new DeviceStateService(deviceRepository);
    }

    @Test
    void setState_updatesDevice() {
        DeviceEntity device = TestFixtures.simpleLight(1);
        when(deviceRepository.findById(device.getId())).thenReturn(Optional.of(device));

        service.setState(device.getId(), DeviceState.ON);

        assertThat(device.getState()).isEqualTo(DeviceState.ON);
    }
}
