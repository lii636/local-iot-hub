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

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.dto.DevicePatchDTO;
import manager.device.service.DeviceService;

@RestController
@RequestMapping("/gateways/{gatewayId}/devices")
@AllArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping
    public ResponseEntity<List<DeviceDTO>> findAll(@PathVariable UUID gatewayId)
            throws EntityNotFoundException {
        List<DeviceDTO> devices = deviceService.findAll(gatewayId);
        return ResponseEntity.ok(devices);
    }

    @GetMapping("/{deviceId}")
    public ResponseEntity<DeviceDTO> getById(@PathVariable UUID gatewayId,
                                             @PathVariable UUID deviceId)
            throws EntityNotFoundException {
        return ResponseEntity.ok(deviceService.getById(gatewayId, deviceId));
    }

    @PostMapping
    public ResponseEntity<DeviceDTO> create(@PathVariable UUID gatewayId,
                                            @Valid @RequestBody DeviceDTO deviceDTO)
            throws EntityNotFoundException {
        return ResponseEntity.status(HttpStatus.CREATED).body(deviceService.create(gatewayId, deviceDTO));
    }

    @PutMapping("/{deviceId}")
    public ResponseEntity<DeviceDTO> update(@PathVariable UUID gatewayId,
                                            @PathVariable UUID deviceId,
                                            @Valid @RequestBody DeviceDTO deviceDTO)
            throws EntityNotFoundException {
        return ResponseEntity.ok(deviceService.updateById(gatewayId, deviceId, deviceDTO));
    }

    @PatchMapping("/{deviceId}")
    public ResponseEntity<DeviceDTO> patch(@PathVariable UUID gatewayId,
                                           @PathVariable UUID deviceId,
                                           @Valid @RequestBody DevicePatchDTO devicePatchDTO)
            throws EntityNotFoundException {
        return ResponseEntity.ok(deviceService.partialUpdateById(gatewayId, deviceId, devicePatchDTO));
    }

    @DeleteMapping("/{deviceId}")
    public ResponseEntity<Void> delete(@PathVariable UUID gatewayId,
                                       @PathVariable UUID deviceId)
            throws EntityNotFoundException {
        deviceService.delete(gatewayId, deviceId);
        return ResponseEntity.noContent().build();
    }
}
