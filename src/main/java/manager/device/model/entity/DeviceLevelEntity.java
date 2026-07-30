package manager.device.model.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter
@Entity
@Table(name = "device_level")
public class DeviceLevelEntity {

    @Id
    @Column(name = "device_id")
    private UUID deviceId;

    @Column(nullable = false)
    private Integer level;

    @Column(nullable = false)
    private Integer lastNonZeroLevel;

    public void setLevel(Integer newLevel){
        if (newLevel != 0){
            lastNonZeroLevel = newLevel;
        }
        level = newLevel;
    }

}
