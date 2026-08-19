package manager.control.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import manager.control.encoder.cmd.factory.CommandEncoderFactory;
import manager.control.encoder.payload.MegaDCmdPayload;
import manager.control.model.cmd.TurnOn;
import manager.control.model.response.CommandResponse;
import manager.control.service.component.validation.DeviceCommandValidator;
import manager.device.model.attributes.DeviceCategory;
import manager.device.model.entity.DeviceEntity;
import manager.device.service.DeviceService;
import manager.gateway.client.factory.GatewayClientFactory;
import manager.support.TestFixtures;

class DeviceControlServiceTest {

    private DeviceService deviceService;
    private DeviceCommandValidator deviceCommandValidator;
    private CommandEncoderFactory commandEncoderFactory;
    private GatewayClientFactory gatewayClientFactory;
    private DeviceControlService service;

    @BeforeEach
    void setUp() {
        deviceService = mock(DeviceService.class);
        deviceCommandValidator = mock(DeviceCommandValidator.class);
        commandEncoderFactory = mock(CommandEncoderFactory.class);
        gatewayClientFactory = mock(GatewayClientFactory.class);
        service = new DeviceControlService(
                deviceService,
                deviceCommandValidator,
                commandEncoderFactory,
                gatewayClientFactory);
    }

    @Test
    void exec_loadsValidatesEncodesAndSends() {
        DeviceEntity device = TestFixtures.simpleLight(1);
        TurnOn cmd = new TurnOn(Optional.empty());
        MegaDCmdPayload encoded = new MegaDCmdPayload("1:1");
        CommandResponse expected = new CommandResponse(200, "OK");

        when(deviceService.getEntityByName("light")).thenReturn(device);
        when(commandEncoderFactory.encode(device, cmd)).thenReturn(encoded);
        when(gatewayClientFactory.exec(device.getGateway(), encoded)).thenReturn(expected);

        assertThat(service.exec("light", cmd)).isEqualTo(expected);

        InOrder order = inOrder(
                deviceService,
                deviceCommandValidator,
                commandEncoderFactory,
                gatewayClientFactory);
        order.verify(deviceService).getEntityByName("light");
        order.verify(deviceCommandValidator)
                .validate(eq(device), eq(cmd), eq(DeviceCategory.LIGHT));
        order.verify(commandEncoderFactory).encode(device, cmd);
        order.verify(gatewayClientFactory).exec(device.getGateway(), encoded);
    }
}
