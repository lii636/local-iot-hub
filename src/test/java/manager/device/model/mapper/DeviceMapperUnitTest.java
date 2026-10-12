package manager.device.model.mapper;

import static org.assertj.core.api.Assertions.assertThat;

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
import manager.support.TestFixtures;

@Tag("unit")
class DeviceMapperUnitTest {

    private DeviceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new DeviceMapperImpl();
    }

    @Test
    void toEntity_ignoresGatewayStateAndLevel() {
        DeviceWriteDTO dto = new DeviceWriteDTO(
                UUID.randomUUID(), DeviceType.DIMMABLE_LIGHT, "dimmer", 2, "room");

        DeviceEntity entity = mapper.toEntity(dto);

        assertThat(entity.getType()).isEqualTo(DeviceType.DIMMABLE_LIGHT);
        assertThat(entity.getName()).isEqualTo("dimmer");
        assertThat(entity.getPort()).isEqualTo(12);
        assertThat(entity.getRoom()).isEqualTo("room");
        assertThat(entity.getGateway()).isNull();
        assertThat(entity.getState()).isNull();
        assertThat(entity.getDeviceLevel()).isNull();
    }

    @Test
    void updateEntityFromWriteDto_preservesIdGatewayStateAndLevel() {
        DeviceEntity entity = TestFixtures.dimmableLight(2);
        UUID id = entity.getId();
        var gateway = entity.getGateway();
        entity.setState(DeviceState.ON);
        DeviceLevelEntity level = DeviceLevelEntity.forDevice(entity);
        level.setLevel(80);
        entity.setDeviceLevel(level);
        DeviceWriteDTO dto = new DeviceWriteDTO(
                UUID.randomUUID(), DeviceType.SIMPLE_LIGHT, "renamed", 99, "hall");

        mapper.updateEntityFromWriteDto(dto, entity);

        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getGateway()).isSameAs(gateway);
        assertThat(entity.getState()).isEqualTo(DeviceState.ON);
        assertThat(entity.getDeviceLevel()).isSameAs(level);
        assertThat(entity.getType()).isEqualTo(DeviceType.SIMPLE_LIGHT);
        assertThat(entity.getName()).isEqualTo("renamed");
        assertThat(entity.getPort()).isEqualTo(99);
        assertThat(entity.getRoom()).isEqualTo("hall");
    }

    @Test
    void updateEntityFromPatchDto_nullsAreIgnored() {
        DeviceEntity entity = TestFixtures.simpleLight(1);
        entity.setState(DeviceState.OFF);
        DevicePatchDTO patch = new DevicePatchDTO(null, "renamed", null, null);

        mapper.updateEntityFromPatchDto(patch, entity);

        assertThat(entity.getName()).isEqualTo("renamed");
        assertThat(entity.getType()).isEqualTo(DeviceType.SIMPLE_LIGHT);
        assertThat(entity.getPort()).isEqualTo(11);
        assertThat(entity.getRoom()).isEqualTo("room");
        assertThat(entity.getState()).isEqualTo(DeviceState.OFF);
    }

    @Test
    void toDTO_projectsLevelFields() {
        DeviceEntity entity = TestFixtures.dimmableLight(2);
        entity.setState(DeviceState.ON);
        DeviceLevelEntity level = DeviceLevelEntity.forDevice(entity);
        level.setLevel(40);
        level.setLastNonZeroLevel(80);
        entity.setDeviceLevel(level);

        DeviceDTO dto = mapper.toDTO(entity);

        assertThat(dto.getGatewayId()).isEqualTo(entity.getGateway().getId());
        assertThat(dto.getLevel()).isEqualTo(40);
        assertThat(dto.getLastNonZeroLevel()).isEqualTo(80);
        assertThat(dto.getState()).isEqualTo(DeviceState.ON);
    }
}
