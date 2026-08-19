package manager.control.service;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import manager.control.encoder.cmd.factory.CommandEncoderFactory;
import manager.control.encoder.payload.EncodedCommand;
import manager.control.model.cmd.SwitchCommand;
import manager.control.model.response.CommandResponse;
import manager.control.service.component.validation.DeviceCommandValidator;
import manager.device.model.entity.DeviceEntity;
import manager.device.service.DeviceService;
import manager.gateway.client.factory.GatewayClientFactory;

@Service
@AllArgsConstructor
public class DeviceControlService {

    private final DeviceService deviceService;
    private final DeviceCommandValidator deviceCommandValidator;
    private final CommandEncoderFactory commandEncoderFactory;
    private final GatewayClientFactory gatewayClientFactory;

    public CommandResponse exec(String deviceName, SwitchCommand cmd) {
        DeviceEntity device = deviceService.getEntityByName(deviceName);
        deviceCommandValidator.validate(device, cmd, device.getType().getCategory());
        EncodedCommand encodedCommand = commandEncoderFactory.encode(device, cmd);
        return gatewayClientFactory.exec(device.getGateway(), encodedCommand);
        // Future: refresh device state from hardware (e.g. cmd=all) after exec
    }
}
