package manager.gateway.repository;

import manager.gateway.model.entity.GatewayEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GatewayRepository extends JpaRepository<GatewayEntity, UUID> {

    List<GatewayEntity> findAllByStateUpdatesEnabledTrue();
}
