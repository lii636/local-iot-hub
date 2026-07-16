package manager.control.service;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import manager.control.encoder.cmd.factory.CommandEncoderFactory;
import manager.control.encoder.payload.EncodedCommand;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.cmd.mapper.SwitchCommandMapper;
import manager.control.model.response.CommandResponse;
import manager.control.service.component.DeviceCapabilityValidator;
import manager.device.model.entity.DeviceEntity;
import manager.device.service.DeviceService;
import manager.gateway.client.GatewayClient;
import manager.gateway.client.factory.GatewayClientFactory;

@Service
@AllArgsConstructor
public class DeviceControlService {
    private DeviceService deviceService;

    private CommandEncoderFactory commandEncoderFactory;
    private GatewayClientFactory gatewayClientFactory;

    private DeviceCapabilityValidator deviceCapabilityValidator;
    

    public CommandResponse exec(String deviceName, SwitchCommand cmd){
        DeviceEntity device = deviceService.getEntityByName(deviceName);
        deviceCapabilityValidator.validate(device,cmd,device.getType().getCategory());
        EncodedCommand encodedCommand =  commandEncoderFactory.encode(device, cmd);

        return gatewayClientFactory.exec(device.getGateway(),encodedCommand);
    }
}
 