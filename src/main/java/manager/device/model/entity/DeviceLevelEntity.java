package manager.device.model.entity;

import java.util.UUID;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@Entity
@Table(name = "device_level")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeviceLevelEntity {

    @Id
    @Column(name = "device_id")
    private UUID deviceId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "device_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private DeviceEntity device;

    @Column
    private Integer level;

    @Column(name = "last_non_zero_level")
    private Integer lastNonZeroLevel;

    public static DeviceLevelEntity forDevice(DeviceEntity device) {
        DeviceLevelEntity entity = new DeviceLevelEntity();
        entity.device = device;
        entity.deviceId = device.getId();
        return entity;
    }
}
