package manager.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseAutoConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.entity.DeviceLevelEntity;
import manager.device.repository.DeviceLevelRepository;
import manager.device.repository.DeviceRepository;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.repository.GatewayRepository;

import jakarta.persistence.EntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ImportAutoConfiguration(LiquibaseAutoConfiguration.class)
@Testcontainers
@Tag("integration")
@TestPropertySource(properties = {
        "spring.liquibase.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class PersistenceContractIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private GatewayRepository gatewayRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private DeviceLevelRepository deviceLevelRepository;

    @Autowired
    private EntityManager entityManager;

    private GatewayEntity enabledGateway;
    private GatewayEntity disabledGateway;
    private DeviceEntity deviceWithLevel;

    @BeforeEach
    void seed() {
        enabledGateway = gatewayRepository.save(gateway("enabled", true));
        disabledGateway = gatewayRepository.save(gateway("disabled", false));

        deviceWithLevel = deviceRepository.save(device(enabledGateway, "dimmer", DeviceType.DIMMABLE_LIGHT, 10));
        DeviceLevelEntity level = DeviceLevelEntity.forDevice(deviceWithLevel);
        level.setLevel(40);
        level.setLastNonZeroLevel(40);
        deviceLevelRepository.save(level);

        deviceRepository.save(device(enabledGateway, "lamp", DeviceType.SIMPLE_LIGHT, 11));
        deviceRepository.save(device(disabledGateway, "other", DeviceType.SIMPLE_LIGHT, 12));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void deleteOneByIdAndGatewayId_deletesOnlyMatchingGatewayScopedRow() {
        UUID deviceId = deviceWithLevel.getId();

        assertThat(deviceRepository.deleteOneByIdAndGatewayId(deviceId, disabledGateway.getId())).isZero();
        assertThat(deviceRepository.findById(deviceId)).isPresent();

        assertThat(deviceRepository.deleteOneByIdAndGatewayId(deviceId, enabledGateway.getId())).isEqualTo(1);
        entityManager.clear();
        assertThat(deviceRepository.findById(deviceId)).isEmpty();
    }

    @Test
    void deleteOneByIdAndGatewayId_cascadesDeviceLevelRow() {
        UUID deviceId = deviceWithLevel.getId();
        assertThat(deviceLevelRepository.findById(deviceId)).isPresent();

        assertThat(deviceRepository.deleteOneByIdAndGatewayId(deviceId, enabledGateway.getId())).isEqualTo(1);
        entityManager.clear();

        assertThat(deviceLevelRepository.findById(deviceId)).isEmpty();
    }

    @Test
    void findByIdAndGatewayId_andFindAllByGatewayId_hydrateDeviceLevelGraph() {
        Optional<DeviceEntity> found = deviceRepository.findByIdAndGatewayId(
                deviceWithLevel.getId(), enabledGateway.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getDeviceLevel()).isNotNull();
        assertThat(found.get().getDeviceLevel().getLevel()).isEqualTo(40);

        List<DeviceEntity> forGateway = deviceRepository.findAllByGatewayId(enabledGateway.getId());
        assertThat(forGateway).hasSize(2);
        DeviceEntity withLevel = forGateway.stream()
                .filter(d -> d.getId().equals(deviceWithLevel.getId()))
                .findFirst()
                .orElseThrow();
        assertThat(withLevel.getDeviceLevel()).isNotNull();
        assertThat(withLevel.getDeviceLevel().getLastNonZeroLevel()).isEqualTo(40);
    }

    @SuppressWarnings("null")
    @Test
    void findAllByStateUpdatesEnabledTrue_filtersDisabledGateways() {
        List<GatewayEntity> enabled = gatewayRepository.findAllByStateUpdatesEnabledTrue();
        assertThat(enabled).extracting(GatewayEntity::getId)
                .containsExactly(enabledGateway.getId());
    }

    @Test
    void findAllWithDevices_loadsDevicesAndDeviceLevels() {
        List<GatewayEntity> gateways = gatewayRepository.findAllWithDevices();
        assertThat(gateways).hasSize(2);

        GatewayEntity loadedEnabled = gateways.stream()
                .filter(g -> g.getId().equals(enabledGateway.getId()))
                .findFirst()
                .orElseThrow();
        assertThat(loadedEnabled.getDevices()).hasSize(2);
        DeviceEntity loadedDevice = loadedEnabled.getDevices().stream()
                .filter(d -> d.getId().equals(deviceWithLevel.getId()))
                .findFirst()
                .orElseThrow();
        assertThat(loadedDevice.getDeviceLevel()).isNotNull();
        assertThat(loadedDevice.getDeviceLevel().getLevel()).isEqualTo(40);
    }

    @Test
    void deleteOneById_andDeleteOneByDeviceId_returnExpectedCounts() {
        UUID levelDeviceId = deviceWithLevel.getId();
        assertThat(deviceLevelRepository.deleteOneByDeviceId(levelDeviceId)).isEqualTo(1);
        assertThat(deviceLevelRepository.deleteOneByDeviceId(levelDeviceId)).isZero();
        entityManager.clear();

        assertThat(gatewayRepository.deleteOneById(disabledGateway.getId())).isEqualTo(1);
        assertThat(gatewayRepository.deleteOneById(disabledGateway.getId())).isZero();
    }

    private static GatewayEntity gateway(String name, boolean stateUpdatesEnabled) {
        GatewayEntity gateway = new GatewayEntity();
        gateway.setName(name);
        gateway.setIpAddress("192.168.1." + (stateUpdatesEnabled ? "10" : "11"));
        gateway.setProtocol(Protocol.MEGA_D);
        gateway.setCredentials("sec");
        gateway.setStateUpdatesEnabled(stateUpdatesEnabled);
        return gateway;
    }

    private static DeviceEntity device(GatewayEntity gateway, String name, DeviceType type, int port) {
        DeviceEntity device = new DeviceEntity();
        device.setGateway(gateway);
        device.setType(type);
        device.setName(name);
        device.setPort(port);
        device.setRoom("room");
        device.setState(DeviceState.UNKNOWN);
        return device;
    }
}
