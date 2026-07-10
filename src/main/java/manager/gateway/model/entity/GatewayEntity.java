package manager.gateway.model.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import manager.gateway.model.attributes.Protocol;

@Entity
@Data
public class GatewayEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private Long id;

    private String name;

    private String ipAddress;

    private Protocol protocol;

    private String credentials;

}
