package manager.gateway.service;

import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import manager.exception.model.ResourceNotFoundException;
import manager.gateway.event.GatewayRefreshClearedEvent;
import manager.gateway.model.dto.GatewayConnection;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.model.dto.GatewayWriteDTO;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.model.mapper.GatewayMapper;
import manager.gateway.repository.GatewayRepository;

/**
 * Naming: {@code find*} = lists/queries (empty OK);
 * {@code get*} = singular API/model or throw;
 * {@code require*} = internal entity/precondition or throw.
 */
@Slf4j
@Service
@AllArgsConstructor
@Transactional
public class GatewayService {

    private final GatewayRepository gatewayRepository;
    private final GatewayMapper gatewayMapper;
    private final ApplicationEventPublisher events;

    public List<GatewayDTO> findAll() {
        return gatewayMapper.toDtoList(gatewayRepository.findAll());
    }

    public List<GatewayConnection> findWithStateUpdatesEnabled() {
        return gatewayMapper.toConnectionList(gatewayRepository.findAllByStateUpdatesEnabledTrue());
    }

    public GatewayDTO getById(UUID id) throws ResourceNotFoundException {
        return gatewayMapper.toDto(requireById(id));
    }

    public GatewayConnection getConnection(UUID id) throws ResourceNotFoundException {
        return gatewayMapper.toConnection(requireById(id));
    }

    public void requireExists(UUID id) throws ResourceNotFoundException {
        requireById(id);
    }

    public GatewayDTO create(GatewayWriteDTO gatewayWriteDTO) {
        GatewayEntity entity = gatewayMapper.toEntity(gatewayWriteDTO);
        GatewayDTO dto = gatewayMapper.toDto(gatewayRepository.save(entity));
        log.info("Created gateway id={}", dto.getId());
        return dto;
    }

    public GatewayDTO updateById(UUID id, GatewayWriteDTO gatewayWriteDTO) throws ResourceNotFoundException {
        GatewayEntity entity = requireById(id);
        boolean wasEnabled = Boolean.TRUE.equals(entity.getStateUpdatesEnabled());
        gatewayMapper.updateEntityFromWriteDto(gatewayWriteDTO, entity);
        GatewayDTO dto = gatewayMapper.toDto(gatewayRepository.save(entity));
        if (wasEnabled && !Boolean.TRUE.equals(entity.getStateUpdatesEnabled())) {
            events.publishEvent(new GatewayRefreshClearedEvent(id));
        }
        return dto;
    }

    public GatewayDTO partialUpdateById(UUID id, GatewayPatchDTO gatewayPatchDTO)
            throws ResourceNotFoundException {
        GatewayEntity entity = requireById(id);
        boolean wasEnabled = Boolean.TRUE.equals(entity.getStateUpdatesEnabled());
        gatewayMapper.updateEntityFromPatchDto(gatewayPatchDTO, entity);
        GatewayDTO dto = gatewayMapper.toDto(gatewayRepository.save(entity));
        if (wasEnabled && !Boolean.TRUE.equals(entity.getStateUpdatesEnabled())) {
            events.publishEvent(new GatewayRefreshClearedEvent(id));
        }
        return dto;
    }

    public void delete(UUID id) throws ResourceNotFoundException {
        if (gatewayRepository.deleteOneById(id) == 0) {
            throw new ResourceNotFoundException("Gateway not found with id: " + id);
        }
        events.publishEvent(new GatewayRefreshClearedEvent(id));
        log.info("Deleted gateway id={}", id);
    }

    private GatewayEntity requireById(UUID id) throws ResourceNotFoundException {
        return gatewayRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gateway not found with id: " + id));
    }
}
