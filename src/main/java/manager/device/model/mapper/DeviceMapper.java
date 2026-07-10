package manager.device.model.mapper;

import manager.device.model.dto.DeviceDTO;
import manager.device.model.entity.DeviceEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DeviceMapper {
    DeviceDTO toDTO(DeviceEntity device);
    DeviceEntity toEntity(DeviceDTO device);
    List<DeviceDTO> toDtoList(List<DeviceEntity> entities);



}
