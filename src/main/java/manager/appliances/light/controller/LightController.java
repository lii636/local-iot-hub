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
import manager.appliances.light.model.dto.CommandResponseDTO;
import manager.appliances.light.model.dto.LightCommandDTO;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.mapper.SwitchCommandMapper;
import manager.control.service.DeviceControlService;
import manager.device.model.attributes.DeviceCategory;
import manager.infrastructure.http.CommandResponse;

@RestController
@AllArgsConstructor
@RequestMapping("/gateways/{gatewayId}/devices/lights")
public class LightController {

    private final SwitchCommandMapper switchCommandMapper;
    private final DeviceControlService deviceControlService;

    @PostMapping("/{deviceId}")
    public ResponseEntity<CommandResponseDTO> lightAction(
            @PathVariable UUID gatewayId,
            @PathVariable UUID deviceId,
            @RequestBody @Valid LightCommandDTO lightCommandDTO) {
        SwitchCommand cmd = switchCommandMapper.toCommand(
                lightCommandDTO.getSwitchAction(), lightCommandDTO.getBrightness());
        CommandResponse response =
                deviceControlService.exec(gatewayId, deviceId, cmd, DeviceCategory.LIGHT);
        return ResponseEntity.ok(new CommandResponseDTO(response.statusCode(), response.body()));
    }
}
