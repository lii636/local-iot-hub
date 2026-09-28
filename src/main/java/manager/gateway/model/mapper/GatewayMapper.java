package manager.gateway.model.mapper;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import manager.gateway.model.dto.GatewayConnection;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.model.dto.GatewayWriteDTO;
import manager.gateway.model.entity.GatewayEntity;

@Mapper(componentModel = "spring")
public interface GatewayMapper {

    @Mapping(target = "credentialsConfigured", expression = "java(hasCredentials(entity))")
    GatewayDTO toDto(GatewayEntity entity);

    List<GatewayDTO> toDtoList(List<GatewayEntity> entities);

    GatewayConnection toConnection(GatewayEntity entity);

    List<GatewayConnection> toConnectionList(List<GatewayEntity> entities);

    /** Null {@code stateUpdatesEnabled} maps to {@code false} (create contract). */
    @Mapping(target = "stateUpdatesEnabled", defaultValue = "false")
    GatewayEntity toEntity(GatewayWriteDTO dto);

    /** Null {@code stateUpdatesEnabled} maps to {@code false} (PUT full-replace contract). */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "stateUpdatesEnabled", defaultValue = "false")
    void updateEntityFromWriteDto(GatewayWriteDTO dto, @MappingTarget GatewayEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateEntityFromPatchDto(GatewayPatchDTO dto, @MappingTarget GatewayEntity entity);

    default boolean hasCredentials(GatewayEntity entity) {
        String credentials = entity.getCredentials();
        return credentials != null && !credentials.isBlank();
    }
}
