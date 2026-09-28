package manager.appliances.light.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import manager.appliances.light.mapper.SwitchCommandMapper;
import manager.appliances.light.model.dto.LightCommandDTO;
import manager.appliances.model.dto.CommandResponseDTO;
import manager.control.model.cmd.SwitchCommand;
import manager.control.service.SwitchControlService;
import manager.device.model.attributes.DeviceCategory;
import manager.infrastructure.http.HttpResponse;

@RestController
@AllArgsConstructor
@RequestMapping("/gateways/{gatewayId}/devices/lights")
public class LightController {

    private final SwitchCommandMapper switchCommandMapper;
    private final SwitchControlService switchControlService;

    @PostMapping("/{deviceId}")
    public ResponseEntity<CommandResponseDTO> lightAction(
            @PathVariable UUID gatewayId,
            @PathVariable UUID deviceId,
            @RequestBody @Valid LightCommandDTO lightCommandDTO) {
        SwitchCommand cmd = switchCommandMapper.toCommand(
                lightCommandDTO.getSwitchAction(), lightCommandDTO.getBrightness());
        HttpResponse response =
                switchControlService.exec(gatewayId, deviceId, cmd, DeviceCategory.LIGHT);
        return ResponseEntity.status(response.statusCode())
                .body(new CommandResponseDTO(response.statusCode(), response.body()));
    }
}
