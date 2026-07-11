package manager.gateway.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.model.mapper.GatewayMapper;
import manager.gateway.repository.GatewayRepository;

@Service
@AllArgsConstructor
@Transactional
public class GatewayService {

    private final GatewayRepository gatewayRepository;
    private final GatewayMapper gatewayMapper;

    public GatewayDTO create(GatewayDTO gatewayDTO) {
        GatewayEntity entity = gatewayMapper.toEntity(gatewayDTO);
        return gatewayMapper.toDTO(gatewayRepository.save(entity));
    }

    public List<GatewayDTO> findAll() {
        return gatewayMapper.toDtoList(gatewayRepository.findAll());
    }

    public GatewayDTO getById(UUID id) throws EntityNotFoundException {
        return gatewayMapper.toDTO(getGateway(id));
    }

    public GatewayDTO updateById(UUID id, GatewayDTO gatewayDTO) throws EntityNotFoundException {
        GatewayEntity entity = getGateway(id);
        gatewayMapper.updateEntityFromDto(gatewayDTO, entity);
        return gatewayMapper.toDTO(gatewayRepository.save(entity));
    }

    public GatewayDTO partialUpdateById(UUID id, GatewayPatchDTO gatewayPatchDTO) throws EntityNotFoundException {
        GatewayEntity entity = getGateway(id);
        gatewayMapper.updateEntityFromPatchDto(gatewayPatchDTO, entity);
        return gatewayMapper.toDTO(gatewayRepository.save(entity));
    }

    public void delete(UUID id) throws EntityNotFoundException {
        if (!gatewayRepository.existsById(id)) {
            throw new EntityNotFoundException("Gateway not found with id: " + id);
        }
        gatewayRepository.deleteById(id);
    }

    private GatewayEntity getGateway(UUID id) throws EntityNotFoundException {
        return gatewayRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Gateway not found with id: " + id));
    }
}
