package manager.device.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.dto.DevicePatchDTO;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.entity.DeviceLevelEntity;
import manager.device.model.mapper.DeviceMapper;
import manager.device.repository.DeviceRepository;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.repository.GatewayRepository;
import manager.support.TestFixtures;

class DeviceServiceLifecycleTest {

    private DeviceRepository deviceRepository;
    private GatewayRepository gatewayRepository;
    private DeviceMapper deviceMapper;
    private DeviceLevelService deviceLevelService;
    private DeviceService service;

    @BeforeEach
    void setUp() {
        deviceRepository = org.mockito.Mockito.mock(DeviceRepository.class);
        gatewayRepository = org.mockito.Mockito.mock(GatewayRepository.class);
        deviceMapper = org.mockito.Mockito.mock(DeviceMapper.class);
        deviceLevelService = org.mockito.Mockito.mock(DeviceLevelService.class);
        service = new DeviceService(deviceRepository, gatewayRepository, deviceMapper, deviceLevelService);
    }

    @Test
    void create_doesNotCreateLevelRow() {
        UUID gatewayId = TestFixtures.gateway().getId();
        GatewayEntity gateway = TestFixtures.gateway();
        DeviceDTO request = new DeviceDTO(
                null, null, DeviceType.DIMMABLE_LIGHT, "dimmer", 2, "room", null, null, null);
        DeviceEntity entity = TestFixtures.dimmableLight(2);
        DeviceDTO response = new DeviceDTO(
                entity.getId(), gatewayId, DeviceType.DIMMABLE_LIGHT, "dimmer", 2, "room",
                DeviceState.UNKNOWN, null, null);

        when(gatewayRepository.findById(gatewayId)).thenReturn(Optional.of(gateway));
        when(deviceMapper.toEntity(request)).thenReturn(entity);
        when(deviceRepository.save(entity)).thenReturn(entity);
        when(deviceMapper.toDTO(entity)).thenReturn(response);

        assertThat(service.create(gatewayId, request)).isEqualTo(response);
        verify(deviceLevelService, never()).create(entity);
    }

    @Test
    void updateById_dimmableToSimple_deletesLevelRow() {
        UUID gatewayId = TestFixtures.gateway().getId();
        DeviceEntity entity = TestFixtures.dimmableLight(2);
        entity.setDeviceLevel(DeviceLevelEntity.forDevice(entity));
        DeviceDTO request = new DeviceDTO(
                null, null, DeviceType.SIMPLE_LIGHT, "dimmer", 2, "room", null, null, null);
        DeviceDTO response = new DeviceDTO(
                entity.getId(), gatewayId, DeviceType.SIMPLE_LIGHT, "dimmer", 2, "room",
                DeviceState.UNKNOWN, null, null);

        when(deviceRepository.findByIdAndGatewayId(entity.getId(), gatewayId)).thenReturn(Optional.of(entity));
        when(deviceRepository.save(entity)).thenReturn(entity);
        when(deviceMapper.toDTO(entity)).thenReturn(response);
        org.mockito.Mockito.doAnswer(invocation -> {
            entity.setType(DeviceType.SIMPLE_LIGHT);
            return null;
        }).when(deviceMapper).updateEntityFromDto(request, entity);

        service.updateById(gatewayId, entity.getId(), request);

        verify(deviceLevelService).deleteByDeviceId(entity.getId());
        assertThat(entity.getDeviceLevel()).isNull();
    }

    @Test
    void partialUpdateById_simpleToDimmable_doesNotCreateLevelRow() {
        UUID gatewayId = TestFixtures.gateway().getId();
        DeviceEntity entity = TestFixtures.simpleLight(1);
        DevicePatchDTO patch = new DevicePatchDTO(DeviceType.DIMMABLE_LIGHT, null, null, null);
        DeviceDTO response = new DeviceDTO(
                entity.getId(), gatewayId, DeviceType.DIMMABLE_LIGHT, "light", 1, "room",
                DeviceState.UNKNOWN, null, null);

        when(deviceRepository.findByIdAndGatewayId(entity.getId(), gatewayId)).thenReturn(Optional.of(entity));
        when(deviceRepository.save(entity)).thenReturn(entity);
        when(deviceMapper.toDTO(entity)).thenReturn(response);
        org.mockito.Mockito.doAnswer(invocation -> {
            entity.setType(DeviceType.DIMMABLE_LIGHT);
            return null;
        }).when(deviceMapper).updateEntityFromPatchDto(patch, entity);

        service.partialUpdateById(gatewayId, entity.getId(), patch);

        verify(deviceLevelService, never()).create(entity);
        verify(deviceLevelService, never()).deleteByDeviceId(entity.getId());
    }
}
