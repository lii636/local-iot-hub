package manager.device.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
import manager.device.repository.DeviceRepository;
import manager.exception.model.ResourceNotFoundException;
import manager.support.TestFixtures;

class DeviceLevelServiceTest {

    private DeviceLevelRepository deviceLevelRepository;
    private DeviceRepository deviceRepository;
    private DeviceLevelService service;

    @BeforeEach
    void setUp() {
        deviceLevelRepository = org.mockito.Mockito.mock(DeviceLevelRepository.class);
        deviceRepository = org.mockito.Mockito.mock(DeviceRepository.class);
        service = new DeviceLevelService(deviceLevelRepository, deviceRepository);
    }

    @Test
    void create_savesLevelRowWithoutDefaults() {
        DeviceEntity device = TestFixtures.dimmableLight(2);
        when(deviceRepository.getReferenceById(device.getId())).thenReturn(device);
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
    void deleteByDeviceId_deletes() {
        UUID id = UUID.randomUUID();

        service.deleteByDeviceId(id);

        verify(deviceLevelRepository).deleteOneByDeviceId(id);
    }

    @Test
    void getByDeviceId_missing_throws() {
        UUID id = UUID.randomUUID();
        when(deviceLevelRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getByDeviceId(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Missing device_level");
    }

    @Test
    void applyLevel_createsRowAndSetsLevel() {
        DeviceEntity device = TestFixtures.dimmableLight(2);
        when(deviceLevelRepository.findById(device.getId())).thenReturn(Optional.empty());
        when(deviceRepository.findById(device.getId())).thenReturn(Optional.of(device));
        when(deviceRepository.getReferenceById(device.getId())).thenReturn(device);
        when(deviceLevelRepository.save(any(DeviceLevelEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DeviceLevelEntity saved = service.applyLevel(device.getId(), 80);

        assertThat(saved.getLevel()).isEqualTo(80);
        assertThat(saved.getLastNonZeroLevel()).isEqualTo(80);
        assertThat(saved.isNew()).isTrue();
        assertThat(device.getDeviceLevel()).isSameAs(saved);
        verify(deviceLevelRepository).save(saved);
    }

    @Test
    void applyLevel_existingRow_mutatesWithoutSave() {
        DeviceEntity device = TestFixtures.dimmableLight(2);
        DeviceLevelEntity existing = DeviceLevelEntity.forDevice(device);
        existing.setLevel(10);
        existing.setLastNonZeroLevel(10);
        device.setDeviceLevel(existing);
        when(deviceLevelRepository.findById(device.getId())).thenReturn(Optional.of(existing));

        DeviceLevelEntity saved = service.applyLevel(device.getId(), 80);

        assertThat(saved.getLevel()).isEqualTo(80);
        assertThat(saved.getLastNonZeroLevel()).isEqualTo(80);
        verify(deviceLevelRepository, never()).save(any());
    }

    @Test
    void applyLevel_zeroDoesNotOverwriteLastNonZero() {
        DeviceEntity device = TestFixtures.dimmableLight(2);
        DeviceLevelEntity existing = DeviceLevelEntity.forDevice(device);
        existing.setLevel(80);
        existing.setLastNonZeroLevel(80);
        device.setDeviceLevel(existing);
        when(deviceLevelRepository.findById(device.getId())).thenReturn(Optional.of(existing));

        DeviceLevelEntity saved = service.applyLevel(device.getId(), 0);

        assertThat(saved.getLevel()).isEqualTo(0);
        assertThat(saved.getLastNonZeroLevel()).isEqualTo(80);
        verify(deviceLevelRepository, never()).save(any());
    }

    @Test
    void applyLevel_nullLevel_throws() {
        DeviceEntity device = TestFixtures.dimmableLight(2);

        assertThatThrownBy(() -> service.applyLevel(device.getId(), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("level must not be null");
    }

    @Test
    void findByDeviceId_returnsOptional() {
        DeviceEntity device = TestFixtures.dimmableLight(2);
        DeviceLevelEntity level = DeviceLevelEntity.forDevice(device);
        when(deviceLevelRepository.findById(device.getId())).thenReturn(Optional.of(level));

        assertThat(service.findByDeviceId(device.getId())).contains(level);
    }
}
