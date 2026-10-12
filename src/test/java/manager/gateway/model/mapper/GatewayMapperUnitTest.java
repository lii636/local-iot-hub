package manager.gateway.model.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import manager.gateway.model.attributes.Protocol;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayWriteDTO;
import manager.gateway.model.entity.GatewayEntity;
import manager.support.TestFixtures;

@Tag("unit")
class GatewayMapperUnitTest {

    private GatewayMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new GatewayMapperImpl();
    }

    @Test
    void toEntity_nullStateUpdatesEnabled_defaultsToFalse() {
        GatewayWriteDTO dto = new GatewayWriteDTO(
                null, "gateway", "10.0.0.1", Protocol.MEGA_D, "sec", null);

        GatewayEntity entity = mapper.toEntity(dto);

        assertThat(entity.getStateUpdatesEnabled()).isFalse();
    }

    @Test
    void updateEntityFromWriteDto_nullStateUpdatesEnabled_overwritesToFalse() {
        GatewayEntity entity = TestFixtures.gateway();
        entity.setStateUpdatesEnabled(true);
        GatewayWriteDTO dto = new GatewayWriteDTO(
                null, "gateway", "10.0.0.1", Protocol.MEGA_D, "sec", null);

        mapper.updateEntityFromWriteDto(dto, entity);

        assertThat(entity.getStateUpdatesEnabled()).isFalse();
    }

    @Test
    void toDto_credentialsConfigured_reflectsBlankVsPresent() {
        GatewayEntity withCreds = TestFixtures.gateway();
        GatewayEntity blankCreds = TestFixtures.gateway("10.0.0.1", "  ");
        GatewayEntity nullCreds = TestFixtures.gateway("10.0.0.1", null);

        GatewayDTO present = mapper.toDto(withCreds);
        GatewayDTO blank = mapper.toDto(blankCreds);
        GatewayDTO missing = mapper.toDto(nullCreds);

        assertThat(present.getCredentialsConfigured()).isTrue();
        assertThat(blank.getCredentialsConfigured()).isFalse();
        assertThat(missing.getCredentialsConfigured()).isFalse();
    }
}
