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


    public List<GatewayDTO> findAll() {
        return gatewayMapper.toDtoList(gatewayRepository.findAll());
    }


    public List<GatewayEntity> findWithStateUpdatesEnabled() {
        return gatewayRepository.findAllByStateUpdatesEnabledTrue();
    }


    public GatewayDTO getById(UUID id) throws EntityNotFoundException {
        return gatewayMapper.toDTO(getGatewayById(id));
    }


    private GatewayEntity getGatewayById(UUID id) throws EntityNotFoundException {
        return gatewayRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Gateway not found with id: " + id));
    }
    

    public GatewayDTO create(GatewayDTO gatewayDTO) {
        GatewayEntity entity = gatewayMapper.toEntity(gatewayDTO);
        return gatewayMapper.toDTO(gatewayRepository.save(entity));
    }


    public GatewayDTO updateById(UUID id, GatewayDTO gatewayDTO) throws EntityNotFoundException {
        gatewayMapper.updateEntityFromDto(gatewayDTO, getGatewayById(id));
        return gatewayMapper.toDTO(gatewayRepository.save(getGatewayById(id)));
    }


    public GatewayDTO partialUpdateById(UUID id, GatewayPatchDTO gatewayPatchDTO) throws EntityNotFoundException {
        gatewayMapper.updateEntityFromPatchDto(gatewayPatchDTO, getGatewayById(id));
        return gatewayMapper.toDTO(gatewayRepository.save(getGatewayById(id)));
    }


    public void delete(UUID id) throws EntityNotFoundException {
        if (!gatewayRepository.existsById(id)) {
            throw new EntityNotFoundException("Gateway not found with id: " + id);
        }
        gatewayRepository.deleteById(id);
    }


}
