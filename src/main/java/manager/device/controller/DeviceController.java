package manager.device.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.dto.DevicePatchDTO;
import manager.device.model.dto.DeviceWriteDTO;
import manager.device.service.DeviceService;

@RestController
@RequestMapping("/gateways/{gatewayId}/devices")
@AllArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;


    @GetMapping
    public ResponseEntity<List<DeviceDTO>> getAllDevices(@PathVariable UUID gatewayId) {
        return ResponseEntity.ok(deviceService.findAll(gatewayId));
    }


    @GetMapping("/{deviceId}")
    public ResponseEntity<DeviceDTO> getDeviceById(@PathVariable UUID gatewayId,
                                                   @PathVariable UUID deviceId) {
        return ResponseEntity.ok(deviceService.getById(gatewayId, deviceId));
    }


    @PostMapping
    public ResponseEntity<DeviceDTO> create(@PathVariable UUID gatewayId,
                                            @Valid @RequestBody DeviceWriteDTO deviceWriteDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deviceService.create(gatewayId, deviceWriteDTO));
    }


    @PutMapping("/{deviceId}")
    public ResponseEntity<DeviceDTO> update(@PathVariable UUID gatewayId,
                                            @PathVariable UUID deviceId,
                                            @Valid @RequestBody DeviceWriteDTO deviceWriteDTO) {
        return ResponseEntity.ok(deviceService.updateById(gatewayId, deviceId, deviceWriteDTO));
    }


    @PatchMapping("/{deviceId}")
    public ResponseEntity<DeviceDTO> patch(@PathVariable UUID gatewayId,
                                           @PathVariable UUID deviceId,
                                           @Valid @RequestBody DevicePatchDTO devicePatchDTO) {
        return ResponseEntity.ok(deviceService.partialUpdateById(gatewayId, deviceId, devicePatchDTO));
    }

    
    @DeleteMapping("/{deviceId}")
    public ResponseEntity<Void> delete(@PathVariable UUID gatewayId,
                                       @PathVariable UUID deviceId) {
        deviceService.delete(gatewayId, deviceId);
        return ResponseEntity.noContent().build();
    }

}
