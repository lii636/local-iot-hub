package manager.gateway.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import manager.gateway.model.entity.GatewayEntity;

@Repository
public interface GatewayRepository extends JpaRepository<GatewayEntity, UUID> {

    List<GatewayEntity> findAllByStateUpdatesEnabledTrue();

    @EntityGraph(attributePaths = {"devices", "devices.deviceLevel"})
    @Query("select distinct g from GatewayEntity g")
    List<GatewayEntity> findAllWithDevices();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from GatewayEntity g where g.id = :id")
    int deleteOneById(@Param("id") UUID id);
}
