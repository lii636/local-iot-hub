package manager.control.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;
import manager.control.encoder.cmd.dispatcher.SwitchCommandEncoderDispatcher;
import manager.control.model.cmd.SwitchCommand;
import manager.control.service.component.validation.DeviceCommandValidator;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceCategory;
import manager.device.service.DeviceService;
import manager.exception.model.InvalidDeviceCategoryException;
import manager.exception.model.ResourceNotFoundException;
import manager.exception.model.UnsupportedCommandException;
import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.dispatcher.GatewayClientDispatcher;
import manager.gateway.client.payload.EncodedCommand;
import manager.gateway.model.dto.GatewayConnection;
import manager.gateway.service.GatewayService;
import manager.infrastructure.http.HttpResponse;

@Service
@AllArgsConstructor
public class SwitchControlService {

    private final DeviceService deviceService;
    private final GatewayService gatewayService;
    private final DeviceCommandValidator deviceCommandValidator;
    private final SwitchCommandEncoderDispatcher switchCommandEncoderDispatcher;
    private final GatewayClientDispatcher gatewayClientDispatcher;

    public HttpResponse exec(
            UUID gatewayId, UUID deviceId, SwitchCommand cmd, DeviceCategory category)
            throws ResourceNotFoundException,
                    InvalidDeviceCategoryException,
                    UnsupportedCommandException,
                    UnsupportedConfigurationException {
        DeviceControlModel device = deviceService.getForControl(gatewayId, deviceId);
        deviceCommandValidator.validate(device, cmd, category);
        EncodedCommand encodedCommand = switchCommandEncoderDispatcher.encode(device, cmd);
        GatewayConnection connection = gatewayService.getConnection(gatewayId);
        return gatewayClientDispatcher.exec(connection, encodedCommand);
    }
}
