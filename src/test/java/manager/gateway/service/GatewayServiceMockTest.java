package manager.gateway.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import manager.exception.model.ResourceNotFoundException;
import manager.gateway.event.GatewayRefreshClearedEvent;
import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayConnection;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.model.dto.GatewayWriteDTO;
import manager.gateway.model.entity.GatewayEntity;
import manager.gateway.model.mapper.GatewayMapper;
import manager.gateway.repository.GatewayRepository;
import manager.support.TestFixtures;

class GatewayServiceMockTest {

    private GatewayRepository gatewayRepository;
    private GatewayMapper gatewayMapper;
    private ApplicationEventPublisher events;
    private GatewayService service;

    @BeforeEach
    void setUp() {
        gatewayRepository = mock(GatewayRepository.class);
        gatewayMapper = mock(GatewayMapper.class);
        events = mock(ApplicationEventPublisher.class);
        service = new GatewayService(gatewayRepository, gatewayMapper, events);
    }

    @Test
    void delete_missing_throwsNotFoundAndDoesNotPublish() {
        UUID id = UUID.randomUUID();
        when(gatewayRepository.deleteOneById(id)).thenReturn(0);

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
        verify(events, never()).publishEvent(any());
    }

    @Test
    void delete_success_publishesRefreshCleared() {
        UUID id = UUID.randomUUID();
        when(gatewayRepository.deleteOneById(id)).thenReturn(1);

        service.delete(id);

        ArgumentCaptor<GatewayRefreshClearedEvent> captor =
                ArgumentCaptor.forClass(GatewayRefreshClearedEvent.class);
        verify(events).publishEvent(captor.capture());
        assertThat(captor.getValue().gatewayId()).isEqualTo(id);
    }

    @Test
    void updateById_enabledToDisabled_publishesRefreshCleared() {
        GatewayEntity entity = TestFixtures.gateway();
        entity.setStateUpdatesEnabled(true);
        UUID id = entity.getId();
        GatewayWriteDTO write = writeDto(null);
        GatewayDTO dto = TestFixtures.gatewayDto();

        when(gatewayRepository.findById(id)).thenReturn(Optional.of(entity));
        when(gatewayRepository.save(entity)).thenReturn(entity);
        when(gatewayMapper.toDto(entity)).thenReturn(dto);
        org.mockito.Mockito.doAnswer(invocation -> {
            entity.setStateUpdatesEnabled(false);
            return null;
        }).when(gatewayMapper).updateEntityFromWriteDto(write, entity);

        service.updateById(id, write);

        verify(events).publishEvent(new GatewayRefreshClearedEvent(id));
    }

    @Test
    void updateById_nullStateUpdatesEnabledMappedFalse_publishesWhenWasEnabled() {
        GatewayEntity entity = TestFixtures.gateway();
        entity.setStateUpdatesEnabled(true);
        UUID id = entity.getId();
        GatewayWriteDTO write = writeDto(null);
        GatewayDTO dto = TestFixtures.gatewayDto();

        when(gatewayRepository.findById(id)).thenReturn(Optional.of(entity));
        when(gatewayRepository.save(entity)).thenReturn(entity);
        when(gatewayMapper.toDto(entity)).thenReturn(dto);
        // Contract: MapStruct defaultValue coerces omitted/null → false on PUT
        org.mockito.Mockito.doAnswer(invocation -> {
            entity.setStateUpdatesEnabled(false);
            return null;
        }).when(gatewayMapper).updateEntityFromWriteDto(eq(write), eq(entity));

        service.updateById(id, write);

        verify(events).publishEvent(new GatewayRefreshClearedEvent(id));
    }

    @Test
    void updateById_staysEnabled_doesNotPublish() {
        GatewayEntity entity = TestFixtures.gateway();
        entity.setStateUpdatesEnabled(true);
        UUID id = entity.getId();
        GatewayWriteDTO write = writeDto(true);
        GatewayDTO dto = new GatewayDTO(id, "gateway", "10.0.0.1", Protocol.MEGA_D, true, true);

        when(gatewayRepository.findById(id)).thenReturn(Optional.of(entity));
        when(gatewayRepository.save(entity)).thenReturn(entity);
        when(gatewayMapper.toDto(entity)).thenReturn(dto);
        org.mockito.Mockito.doAnswer(invocation -> {
            entity.setStateUpdatesEnabled(true);
            return null;
        }).when(gatewayMapper).updateEntityFromWriteDto(write, entity);

        service.updateById(id, write);

        verify(events, never()).publishEvent(any());
    }

    @Test
    void partialUpdateById_enabledToDisabled_publishesRefreshCleared() {
        GatewayEntity entity = TestFixtures.gateway();
        entity.setStateUpdatesEnabled(true);
        UUID id = entity.getId();
        GatewayPatchDTO patch = new GatewayPatchDTO(null, null, null, null, false);
        GatewayDTO dto = TestFixtures.gatewayDto();

        when(gatewayRepository.findById(id)).thenReturn(Optional.of(entity));
        when(gatewayRepository.save(entity)).thenReturn(entity);
        when(gatewayMapper.toDto(entity)).thenReturn(dto);
        org.mockito.Mockito.doAnswer(invocation -> {
            entity.setStateUpdatesEnabled(false);
            return null;
        }).when(gatewayMapper).updateEntityFromPatchDto(patch, entity);

        service.partialUpdateById(id, patch);

        verify(events).publishEvent(new GatewayRefreshClearedEvent(id));
    }

    @Test
    void partialUpdateById_omittedFlag_doesNotPublish() {
        GatewayEntity entity = TestFixtures.gateway();
        entity.setStateUpdatesEnabled(true);
        UUID id = entity.getId();
        GatewayPatchDTO patch = new GatewayPatchDTO("renamed", null, null, null, null);
        GatewayDTO dto = new GatewayDTO(id, "renamed", "10.0.0.1", Protocol.MEGA_D, true, true);

        when(gatewayRepository.findById(id)).thenReturn(Optional.of(entity));
        when(gatewayRepository.save(entity)).thenReturn(entity);
        when(gatewayMapper.toDto(entity)).thenReturn(dto);
        org.mockito.Mockito.doAnswer(invocation -> {
            entity.setName("renamed");
            return null;
        }).when(gatewayMapper).updateEntityFromPatchDto(patch, entity);

        service.partialUpdateById(id, patch);

        verify(events, never()).publishEvent(any());
    }

    @Test
    void getConnection_and_findWithStateUpdatesEnabled_delegateToMapper() {
        GatewayEntity entity = TestFixtures.gateway();
        GatewayConnection connection = TestFixtures.gatewayConnection();
        when(gatewayRepository.findById(entity.getId())).thenReturn(Optional.of(entity));
        when(gatewayMapper.toConnection(entity)).thenReturn(connection);
        when(gatewayRepository.findAllByStateUpdatesEnabledTrue()).thenReturn(List.of(entity));
        when(gatewayMapper.toConnectionList(List.of(entity))).thenReturn(List.of(connection));

        assertThat(service.getConnection(entity.getId())).isEqualTo(connection);
        assertThat(service.findWithStateUpdatesEnabled()).containsExactly(connection);
    }

    @Test
    void requireExists_missing_throws() {
        UUID id = UUID.randomUUID();
        when(gatewayRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.requireExists(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static GatewayWriteDTO writeDto(Boolean stateUpdatesEnabled) {
        return new GatewayWriteDTO(
                null,
                "main",
                "10.0.0.1",
                Protocol.MEGA_D,
                "sec",
                stateUpdatesEnabled);
    }
}
