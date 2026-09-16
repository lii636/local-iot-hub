package manager.device.model.entity;

import java.util.UUID;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.data.domain.Persistable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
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
public class DeviceLevelEntity implements Persistable<UUID> {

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

    /**
     * {@code @MapsId} assigns the PK up front, so Spring Data must be told the row is new
     * or {@code save()} calls {@code merge()} and Hibernate fails with a null identifier.
     */
    @Transient
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private boolean isNew = true;

    public static DeviceLevelEntity forDevice(DeviceEntity device) {
        DeviceLevelEntity entity = new DeviceLevelEntity();
        entity.device = device;
        entity.deviceId = device.getId();
        return entity;
    }

    @Override
    public UUID getId() {
        return deviceId;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.isNew = false;
    }
}
