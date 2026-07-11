package manager.device.model.mapper;

import manager.device.model.dto.DeviceDTO;
import manager.device.model.dto.DevicePatchDTO;
import manager.device.model.entity.DeviceEntity;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DeviceMapper {

    @Mapping(target = "gatewayId", source = "gateway.id")
    DeviceDTO toDTO(DeviceEntity device);

    @Mapping(target = "gateway", ignore = true)
    @Mapping(target = "state", ignore = true)
    DeviceEntity toEntity(DeviceDTO device);

    List<DeviceDTO> toDtoList(List<DeviceEntity> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gateway", ignore = true)
    @Mapping(target = "state", ignore = true)
    void updateEntityFromDto(DeviceDTO dto, @MappingTarget DeviceEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gateway", ignore = true)
    @Mapping(target = "state", ignore = true)
    void updateEntityFromPatchDto(DevicePatchDTO dto, @MappingTarget DeviceEntity entity);
}
