package manager.device.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import manager.device.model.entity.DeviceEntity;
import manager.device.model.entity.DeviceLevelEntity;
import manager.device.repository.DeviceLevelRepository;
import manager.support.TestFixtures;

class DeviceLevelServiceTest {

    private DeviceLevelRepository deviceLevelRepository;
    private DeviceLevelService service;

    @BeforeEach
    void setUp() {
        deviceLevelRepository = org.mockito.Mockito.mock(DeviceLevelRepository.class);
        service = new DeviceLevelService(deviceLevelRepository);
    }

    @Test
    void create_savesLevelRowWithoutDefaults() {
        DeviceEntity device = TestFixtures.dimmableLight(2);
        when(deviceLevelRepository.save(any(DeviceLevelEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DeviceLevelEntity saved = service.create(device);

        ArgumentCaptor<DeviceLevelEntity> captor = ArgumentCaptor.forClass(DeviceLevelEntity.class);
        verify(deviceLevelRepository).save(captor.capture());
        assertThat(captor.getValue().getLevel()).isNull();
        assertThat(captor.getValue().getLastNonZeroLevel()).isNull();
        assertThat(device.getDeviceLevel()).isSameAs(saved);
    }

    @Test
    void deleteByDeviceId_whenPresent_deletes() {
        UUID id = UUID.randomUUID();
        when(deviceLevelRepository.existsById(id)).thenReturn(true);

        service.deleteByDeviceId(id);

        verify(deviceLevelRepository).deleteById(id);
    }

    @Test
    void getByDeviceId_missing_throws() {
        UUID id = UUID.randomUUID();
        when(deviceLevelRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getByDeviceId(id))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Missing device_level");
    }

    @Test
    void findByDeviceId_returnsOptional() {
        DeviceEntity device = TestFixtures.dimmableLight(2);
        DeviceLevelEntity level = DeviceLevelEntity.forDevice(device);
        when(deviceLevelRepository.findById(device.getId())).thenReturn(Optional.of(level));

        assertThat(service.findByDeviceId(device.getId())).contains(level);
    }
}
