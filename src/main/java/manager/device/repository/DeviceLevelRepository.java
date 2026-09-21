package manager.device.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import manager.device.model.entity.DeviceLevelEntity;

@Repository
public interface DeviceLevelRepository extends JpaRepository<DeviceLevelEntity, UUID> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from DeviceLevelEntity l where l.deviceId = :deviceId")
    int deleteOneByDeviceId(@Param("deviceId") UUID deviceId);
}
