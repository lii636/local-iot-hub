package manager.device.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import manager.device.model.entity.DeviceLevelEntity;

@Repository
public interface DeviceLevelRepository extends JpaRepository<DeviceLevelEntity, UUID> {
}
