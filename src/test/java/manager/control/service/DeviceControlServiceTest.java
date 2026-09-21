package manager.control.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import manager.control.encoder.cmd.dispatcher.CommandEncoderDispatcher;
import manager.control.model.cmd.TurnOn;
import manager.control.service.component.validation.DeviceCommandValidator;
import manager.device.model.DeviceControlModel;
import manager.device.model.attributes.DeviceCategory;
import manager.device.service.DeviceService;
import manager.gateway.client.dispatcher.GatewayClientDispatcher;
import manager.gateway.client.payload.MegaDCmdPayload;
import manager.gateway.model.dto.GatewayConnection;
import manager.gateway.service.GatewayService;
import manager.infrastructure.http.CommandResponse;
import manager.support.TestFixtures;

class DeviceControlServiceTest {

    private static final UUID GATEWAY_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DEVICE_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    private DeviceService deviceService;
    private GatewayService gatewayService;
    private DeviceCommandValidator deviceCommandValidator;
    private CommandEncoderDispatcher commandEncoderDispatcher;
    private GatewayClientDispatcher gatewayClientDispatcher;
    private DeviceControlService service;

    @BeforeEach
    void setUp() {
        deviceService = mock(DeviceService.class);
        gatewayService = mock(GatewayService.class);
        deviceCommandValidator = mock(DeviceCommandValidator.class);
        commandEncoderDispatcher = mock(CommandEncoderDispatcher.class);
        gatewayClientDispatcher = mock(GatewayClientDispatcher.class);
        service = new DeviceControlService(
                deviceService,
                gatewayService,
                deviceCommandValidator,
                commandEncoderDispatcher,
                gatewayClientDispatcher);
    }

    @Test
    void exec_loadsValidatesEncodesAndSends() {
        DeviceControlModel device = TestFixtures.simpleLightControl(1);
        GatewayConnection connection = TestFixtures.gatewayConnection();
        TurnOn cmd = new TurnOn(Optional.empty());
        MegaDCmdPayload encoded = new MegaDCmdPayload("1:1");
        CommandResponse expected = new CommandResponse(200, "OK");

        when(deviceService.getForControl(GATEWAY_ID, DEVICE_ID)).thenReturn(device);
        when(commandEncoderDispatcher.encode(device, cmd)).thenReturn(encoded);
        when(gatewayService.getConnection(GATEWAY_ID)).thenReturn(connection);
        when(gatewayClientDispatcher.exec(connection, encoded)).thenReturn(expected);

        assertThat(service.exec(GATEWAY_ID, DEVICE_ID, cmd, DeviceCategory.LIGHT)).isEqualTo(expected);

        InOrder order = inOrder(
                deviceService,
                deviceCommandValidator,
                commandEncoderDispatcher,
                gatewayService,
                gatewayClientDispatcher);
        order.verify(deviceService).getForControl(GATEWAY_ID, DEVICE_ID);
        order.verify(deviceCommandValidator)
                .validate(eq(device), eq(cmd), eq(DeviceCategory.LIGHT));
        order.verify(commandEncoderDispatcher).encode(device, cmd);
        order.verify(gatewayService).getConnection(GATEWAY_ID);
        order.verify(gatewayClientDispatcher).exec(connection, encoded);
    }
}
