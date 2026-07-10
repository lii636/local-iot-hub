package manager.gateway.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.model.mapper.GatewayMapper;
import manager.gateway.repository.GatewayRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class GatewayService {

    private final GatewayRepository gatewayRepository;
    private final GatewayMapper gatewayMapper;

    public GatewayDTO createGateway(GatewayDTO gatewayDTO) {
        GatewayEntity entity = gatewayMapper.toEntity(gatewayDTO);
        return gatewayMapper.toDTO(gatewayRepository.save(entity));
    }

    public List<GatewayDTO> getAllGateways() {
        return gatewayMapper.toDtoList(gatewayRepository.findAll());
    }

    public GatewayDTO getGatewayById(Long id) {
        GatewayEntity entity = gatewayRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Gateway not found with id: " + id));
        return gatewayMapper.toDTO(entity);
    }

    public GatewayDTO updateGateway(Long id, GatewayDTO gatewayDTO) {
        GatewayEntity entity = gatewayRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Gateway not found with id: " + id));
        gatewayMapper.updateEntityFromDto(gatewayDTO, entity);
        return gatewayMapper.toDTO(gatewayRepository.save(entity));
    }

    public GatewayDTO patchGateway(Long id, GatewayPatchDTO gatewayPatchDTO) {
        GatewayEntity entity = gatewayRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Gateway not found with id: " + id));
        gatewayMapper.updateEntityFromPatchDto(gatewayPatchDTO, entity);
        return gatewayMapper.toDTO(gatewayRepository.save(entity));
    }

    public void deleteGateway(Long id) {
        if (!gatewayRepository.existsById(id)) {
            throw new EntityNotFoundException("Gateway not found with id: " + id);
        }
        gatewayRepository.deleteById(id);
    }
}
