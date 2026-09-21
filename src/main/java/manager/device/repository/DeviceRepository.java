package manager.device.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import manager.device.model.entity.DeviceEntity;

@Repository
public interface DeviceRepository extends JpaRepository<DeviceEntity, UUID> {

    @EntityGraph(attributePaths = "deviceLevel")
    List<DeviceEntity> findAllByGatewayId(UUID gatewayId);

    @EntityGraph(attributePaths = "deviceLevel")
    Optional<DeviceEntity> findByIdAndGatewayId(UUID deviceId, UUID gatewayId);

    Optional<DeviceEntity> findByName(String name);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from DeviceEntity d where d.id = :deviceId and d.gateway.id = :gatewayId")
    int deleteOneByIdAndGatewayId(@Param("deviceId") UUID deviceId, @Param("gatewayId") UUID gatewayId);
}
