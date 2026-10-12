package manager.device.model.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;
import manager.gateway.model.entity.GatewayEntity;

import java.util.UUID;

@Data
@Entity
@Table(name = "devices", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"gateway_id", "port"})
})
public class DeviceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gateway_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private GatewayEntity gateway;

    @Enumerated(EnumType.STRING)
    private DeviceType type;

    private String name;

    private Integer port;

    private String room;

    @Enumerated(EnumType.STRING)
    private DeviceState state;

    @OneToOne(mappedBy = "device", fetch = FetchType.LAZY, orphanRemoval = true)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private DeviceLevelEntity deviceLevel;
}
