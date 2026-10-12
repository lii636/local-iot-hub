package manager.inventory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.entity.DeviceLevelEntity;
import manager.device.model.mapper.DeviceMapper;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.model.mapper.GatewayMapper;
import manager.gateway.repository.GatewayRepository;
import manager.inventory.model.dto.InventoryDTO;
import manager.support.TestFixtures;

@Tag("unit")
class InventoryServiceUnitTest {

    private GatewayRepository gatewayRepository;
    private GatewayMapper gatewayMapper;
    private DeviceMapper deviceMapper;
    private InventoryService service;

    @BeforeEach
    void setUp() {
        gatewayRepository = mock(GatewayRepository.class);
        gatewayMapper = mock(GatewayMapper.class);
        deviceMapper = mock(DeviceMapper.class);
        service = new InventoryService(gatewayRepository, gatewayMapper, deviceMapper);
    }

    @Test
    void findAll_flattensDevicesAndMapsWithExistingMappers() {
        GatewayEntity gateway = TestFixtures.gateway();
        DeviceEntity device = TestFixtures.dimmableLight(2);
        DeviceLevelEntity level = DeviceLevelEntity.forDevice(device);
        level.setLevel(40);
        level.setLastNonZeroLevel(80);
        device.setDeviceLevel(level);
        gateway.setDevices(List.of(device));

        GatewayDTO gatewayDto = TestFixtures.gatewayDto();
        DeviceDTO deviceDto = new DeviceDTO(
                device.getId(),
                gateway.getId(),
                DeviceType.DIMMABLE_LIGHT,
                "dimmer",
                12,
                "room",
                DeviceState.UNKNOWN,
                40,
                80);

        when(gatewayRepository.findAllWithDevices()).thenReturn(List.of(gateway));
        when(gatewayMapper.toDtoList(List.of(gateway))).thenReturn(List.of(gatewayDto));
        when(deviceMapper.toDtoList(List.of(device))).thenReturn(List.of(deviceDto));

        InventoryDTO inventory = service.findAll();

        assertThat(inventory.getGateways()).containsExactly(gatewayDto);
        assertThat(inventory.getDevices()).containsExactly(deviceDto);
        verify(gatewayRepository).findAllWithDevices();
    }
}
