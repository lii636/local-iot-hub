package manager.control.service;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.mapper.SwitchCommandMapper;
import manager.control.model.response.CommandResponseDTO;
import manager.control.service.component.DeviceCapabilityValidator;
import manager.device.model.entity.DeviceEntity;
import manager.device.service.DeviceService;

@Service
@AllArgsConstructor
public class DeviceControlService {
    private DeviceService deviceService;
    private SwitchCommandMapper switchCommandMapper;
    private DeviceCapabilityValidator deviceCapabilityValidator;

    public CommandResponseDTO exec(String deviceName, SwitchCommand cmd){
        DeviceEntity device = deviceService.getEntityByName(deviceName);
        deviceCapabilityValidator.validate(device,cmd,device.getType().getCategory());
        

        return new CommandResponseDTO(deviceName, switchCommandMapper.toAction(cmd));
    }
}
 