package manager.gateway.model.mapper;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.model.entity.GatewayEntity;

@Mapper(componentModel = "spring")
public interface GatewayMapper {

    GatewayDTO toDTO(GatewayEntity entity);

    @Mapping(target = "stateUpdatesEnabled", defaultValue = "false")
    GatewayEntity toEntity(GatewayDTO dto);

    List<GatewayDTO> toDtoList(List<GatewayEntity> entities);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(GatewayDTO dto, @MappingTarget GatewayEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntityFromPatchDto(GatewayPatchDTO dto, @MappingTarget GatewayEntity entity);
}
