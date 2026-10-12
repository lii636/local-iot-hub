package manager.device.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.dto.DevicePatchDTO;
import manager.device.model.dto.DeviceWriteDTO;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.entity.DeviceLevelEntity;
import manager.device.model.mapper.DeviceMapper;
import manager.device.repository.DeviceRepository;
import manager.exception.model.ResourceNotFoundException;
import manager.gateway.service.GatewayService;
import manager.support.TestFixtures;

@Tag("unit")
class DeviceServiceUnitTest {

    private DeviceRepository deviceRepository;
    private GatewayService gatewayService;
    private DeviceMapper deviceMapper;
    private DeviceLevelService deviceLevelService;
    private DeviceService service;

    @BeforeEach
    void setUp() {
        deviceRepository = mock(DeviceRepository.class);
        gatewayService = mock(GatewayService.class);
        deviceMapper = mock(DeviceMapper.class);
        deviceLevelService = mock(DeviceLevelService.class);
        service = new DeviceService(deviceRepository, gatewayService, deviceMapper, deviceLevelService);
    }

    @Test
    void create_doesNotCreateLevelRow() {
        UUID gatewayId = TestFixtures.gateway().getId();
        DeviceWriteDTO request = new DeviceWriteDTO(
                null, DeviceType.DIMMABLE_LIGHT, "dimmer", 2, "room");
        DeviceEntity entity = TestFixtures.dimmableLight(2);
        DeviceDTO response = new DeviceDTO(
                entity.getId(), gatewayId, DeviceType.DIMMABLE_LIGHT, "dimmer", 2, "room",
                DeviceState.UNKNOWN, null, null);

        when(gatewayService.requireById(gatewayId)).thenReturn(TestFixtures.gateway());
        when(deviceMapper.toEntity(request)).thenReturn(entity);
        when(deviceRepository.save(entity)).thenReturn(entity);
        when(deviceMapper.toDTO(entity)).thenReturn(response);

        assertThat(service.create(gatewayId, request)).isEqualTo(response);
        verify(gatewayService).requireById(gatewayId);
        assertThat(entity.getGateway().getId()).isEqualTo(gatewayId);
        assertThat(entity.getState()).isEqualTo(DeviceState.UNKNOWN);
        verifyNoInteractions(deviceLevelService);
    }

    @Test
    void updateById_dimmableToSimple_deletesLevelRow() {
        UUID gatewayId = TestFixtures.gateway().getId();
        DeviceEntity entity = TestFixtures.dimmableLight(2);
        entity.setDeviceLevel(DeviceLevelEntity.forDevice(entity));
        DeviceWriteDTO request = new DeviceWriteDTO(
                null, DeviceType.SIMPLE_LIGHT, "dimmer", 2, "room");
        DeviceDTO response = new DeviceDTO(
                entity.getId(), gatewayId, DeviceType.SIMPLE_LIGHT, "dimmer", 2, "room",
                DeviceState.UNKNOWN, null, null);

        when(deviceRepository.findByIdAndGatewayId(entity.getId(), gatewayId)).thenReturn(Optional.of(entity));
        when(deviceRepository.save(entity)).thenReturn(entity);
        when(deviceMapper.toDTO(entity)).thenReturn(response);
        doAnswer(invocation -> {
            entity.setType(DeviceType.SIMPLE_LIGHT);
            return null;
        }).when(deviceMapper).updateEntityFromWriteDto(request, entity);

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
        doAnswer(invocation -> {
            entity.setType(DeviceType.DIMMABLE_LIGHT);
            return null;
        }).when(deviceMapper).updateEntityFromPatchDto(patch, entity);

        service.partialUpdateById(gatewayId, entity.getId(), patch);

        verifyNoInteractions(deviceLevelService);
    }

    @Test
    void delete_success_delegatesToRepository() {
        UUID gatewayId = TestFixtures.gateway().getId();
        UUID deviceId = TestFixtures.simpleLight(1).getId();
        when(deviceRepository.deleteOneByIdAndGatewayId(deviceId, gatewayId)).thenReturn(1);

        service.delete(gatewayId, deviceId);

        verify(gatewayService).requireExists(gatewayId);
        verify(deviceRepository).deleteOneByIdAndGatewayId(deviceId, gatewayId);
    }

    @Test
    void delete_zeroRows_throwsNotFound() {
        UUID gatewayId = TestFixtures.gateway().getId();
        UUID deviceId = UUID.randomUUID();
        when(deviceRepository.deleteOneByIdAndGatewayId(deviceId, gatewayId)).thenReturn(0);

        assertThatThrownBy(() -> service.delete(gatewayId, deviceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(deviceId.toString());
        verify(gatewayService).requireExists(gatewayId);
    }

    @Test
    void getById_missingDevice_throwsNotFound() {
        UUID gatewayId = TestFixtures.gateway().getId();
        UUID deviceId = UUID.randomUUID();
        when(deviceRepository.findByIdAndGatewayId(deviceId, gatewayId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(gatewayId, deviceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(deviceId.toString());
        verify(gatewayService).requireExists(gatewayId);
    }

    @Test
    void getById_missingGateway_throwsGatewayNotFound() {
        UUID gatewayId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Gateway not found with id: " + gatewayId))
                .when(gatewayService).requireExists(gatewayId);

        assertThatThrownBy(() -> service.getById(gatewayId, deviceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(gatewayId.toString());
        verifyNoInteractions(deviceRepository);
    }

    @Test
    void updateById_missingDevice_throwsNotFound() {
        UUID gatewayId = TestFixtures.gateway().getId();
        UUID deviceId = UUID.randomUUID();
        DeviceWriteDTO request = new DeviceWriteDTO(
                null, DeviceType.SIMPLE_LIGHT, "light", 1, "room");
        when(deviceRepository.findByIdAndGatewayId(deviceId, gatewayId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateById(gatewayId, deviceId, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(gatewayService).requireExists(gatewayId);
    }

    @Test
    void updateById_missingGateway_throwsGatewayNotFound() {
        UUID gatewayId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        DeviceWriteDTO request = new DeviceWriteDTO(
                null, DeviceType.SIMPLE_LIGHT, "light", 1, "room");
        doThrow(new ResourceNotFoundException("Gateway not found with id: " + gatewayId))
                .when(gatewayService).requireExists(gatewayId);

        assertThatThrownBy(() -> service.updateById(gatewayId, deviceId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(gatewayId.toString());
        verifyNoInteractions(deviceRepository);
    }

    @Test
    void partialUpdateById_missingDevice_throwsNotFound() {
        UUID gatewayId = TestFixtures.gateway().getId();
        UUID deviceId = UUID.randomUUID();
        DevicePatchDTO patch = new DevicePatchDTO(null, "renamed", null, null);
        when(deviceRepository.findByIdAndGatewayId(deviceId, gatewayId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.partialUpdateById(gatewayId, deviceId, patch))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(gatewayService).requireExists(gatewayId);
    }

    @Test
    void delete_missingGateway_throwsGatewayNotFound() {
        UUID gatewayId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Gateway not found with id: " + gatewayId))
                .when(gatewayService).requireExists(gatewayId);

        assertThatThrownBy(() -> service.delete(gatewayId, deviceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(gatewayId.toString());
        verifyNoInteractions(deviceRepository);
    }

    @Test
    void create_missingGateway_throwsNotFound() {
        UUID gatewayId = UUID.randomUUID();
        DeviceWriteDTO request = new DeviceWriteDTO(
                null, DeviceType.SIMPLE_LIGHT, "light", 1, "room");
        when(deviceMapper.toEntity(request)).thenReturn(TestFixtures.simpleLight(1));
        doThrow(new ResourceNotFoundException("Gateway not found with id: " + gatewayId))
                .when(gatewayService).requireById(gatewayId);

        assertThatThrownBy(() -> service.create(gatewayId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(gatewayId.toString());
        verifyNoInteractions(deviceRepository);
    }

    @Test
    void findAll_missingGateway_throwsNotFound() {
        UUID gatewayId = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Gateway not found with id: " + gatewayId))
                .when(gatewayService).requireExists(gatewayId);

        assertThatThrownBy(() -> service.findAll(gatewayId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(gatewayId.toString());
        verifyNoInteractions(deviceRepository);
    }
}
