package manager.light.controller;


import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import manager.control.cmd.dto.CommandResponseDTO;
import manager.control.service.DeviceControlService;
import manager.light.model.dto.LightCommandDTO;


@RestController
@AllArgsConstructor
@RequestMapping("/lights")
public class LightsController {

    private DeviceControlService deviceControlService;

    @PostMapping("/{name}")
    public CommandResponseDTO lightAction(@PathVariable String deviceName, @RequestBody @Valid LightCommandDTO cmd){
        return deviceControlService.exec(deviceName,cmd);
    }
}
