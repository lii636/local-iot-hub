package manager.gateway.controller;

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
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.service.GatewayService;

@RestController
@RequestMapping("/gateways")
@AllArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;

    @GetMapping
    public ResponseEntity<List<GatewayDTO>> getAllGateways() {
        List<GatewayDTO> gateways = gatewayService.findAll();
        return ResponseEntity.ok(gateways);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GatewayDTO> getGatewayById(@PathVariable UUID id)
            throws EntityNotFoundException {
        GatewayDTO gateway = gatewayService.getById(id);
        return ResponseEntity.ok(gateway);
    }

    @PostMapping
    public ResponseEntity<GatewayDTO> createGateway(@Valid @RequestBody GatewayDTO gatewayDTO) {
        GatewayDTO created = gatewayService.create(gatewayDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GatewayDTO> updateGateway(@PathVariable UUID id,
                                                    @Valid @RequestBody GatewayDTO gatewayDTO)
            throws EntityNotFoundException {
        GatewayDTO updated = gatewayService.updateById(id, gatewayDTO);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<GatewayDTO> patchGateway(@PathVariable UUID id,
                                                   @Valid @RequestBody GatewayPatchDTO gatewayPatchDTO)
            throws EntityNotFoundException {
        GatewayDTO updated = gatewayService.partialUpdateById(id, gatewayPatchDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGateway(@PathVariable UUID id)
            throws EntityNotFoundException {
        gatewayService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
