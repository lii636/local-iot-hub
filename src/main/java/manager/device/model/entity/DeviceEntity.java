package manager.device.model.entity;


import jakarta.persistence.*;
import lombok.Data;
import manager.device.model.attributes.DeviceState;
import manager.device.model.attributes.DeviceType;

@Data
@Entity
public class DeviceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private Long id;

    private Long gatewayId;

    private DeviceType type;

    @Column(unique = true)
    private String name;

    @Column(unique = true)
    private Integer port;

    private DeviceState state;
}
