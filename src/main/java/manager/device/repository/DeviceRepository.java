package manager.device.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import manager.device.model.entity.DeviceEntity;

@Repository
public interface DeviceRepository extends JpaRepository<DeviceEntity, UUID> {

    @EntityGraph(attributePaths = "deviceLevel")
    List<DeviceEntity> findAllByGatewayId(UUID gatewayId);

    @EntityGraph(attributePaths = "deviceLevel")
    Optional<DeviceEntity> findByIdAndGatewayId(UUID deviceId, UUID gatewayId);

    Optional<DeviceEntity> findByName(String name);

    boolean existsByIdAndGatewayId(UUID deviceId, UUID gatewayId);
}
