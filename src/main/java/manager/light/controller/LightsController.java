package manager.light.controller;


import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.mapper.SwitchCommandMapper;
import manager.control.model.response.CommandResponseDTO;
import manager.control.service.DeviceControlService;
import manager.light.model.dto.LightCommandDTO;


@RestController
@AllArgsConstructor
@RequestMapping("/lights")
public class LightsController {

    // TODO advanced mapper for light in v2, that uses switchCommandMapper
    private SwitchCommandMapper switchCommandMapper;
    private DeviceControlService deviceControlService;

    @PostMapping("/{name}")
    public CommandResponseDTO lightAction(@PathVariable String deviceName, @RequestBody @Valid LightCommandDTO lightCommandDTO) {
        SwitchCommand cmd = switchCommandMapper.toCommand(lightCommandDTO.getSwitchAction(), lightCommandDTO.getBrightness());
        return deviceControlService.exec(deviceName, cmd);
    }
}
