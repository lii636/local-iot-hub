package manager.gateway.model.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import manager.gateway.model.attributes.Protocol;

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

}
