package manager.gateway.model.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import manager.device.model.entity.DeviceEntity;
import manager.gateway.model.attributes.Protocol;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Table(name = "gateways")
public class GatewayEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    private String ipAddress;

    @Enumerated(EnumType.STRING)
    private Protocol protocol;

    private String credentials;

    private Boolean stateUpdatesEnabled = false;

    @OneToMany(mappedBy = "gateway", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<DeviceEntity> devices = new ArrayList<>();

}
