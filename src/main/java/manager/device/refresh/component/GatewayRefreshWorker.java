package manager.device.refresh.component;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.AllArgsConstructor;
import manager.device.model.entity.DeviceEntity;
import manager.device.service.DeviceService;
import manager.gateway.client.status.factory.GatewayStatusReaderFactory;
import manager.gateway.client.status.model.PortReading;
import manager.gateway.model.entity.GatewayEntity;

@Component
@AllArgsConstructor
public class GatewayRefreshWorker {

    private final GatewayStatusReaderFactory statusReaderFactory;
    private final DeviceService deviceService;
    private final PortReadingApplier applier;

    public void refresh(GatewayEntity gateway) {
        List<PortReading> readings = statusReaderFactory.readAll(gateway);
        List<DeviceEntity> devices = deviceService.findEntitiesByGatewayId(gateway.getId());
        applier.applyAll(devices, readings);
    }
}
