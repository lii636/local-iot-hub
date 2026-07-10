package manager.gateway.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.service.GatewayService;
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

import java.util.List;

@RestController
@RequestMapping("/gateways")
@AllArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;

    @GetMapping
    public ResponseEntity<List<GatewayDTO>> getAllGateways() {
        List<GatewayDTO> gateways = gatewayService.getAllGateways();
        return ResponseEntity.ok(gateways);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GatewayDTO> getGatewayById(@PathVariable Long id) {
        GatewayDTO gateway = gatewayService.getGatewayById(id);
        return ResponseEntity.ok(gateway);
    }

    @PostMapping
    public ResponseEntity<GatewayDTO> createGateway(@Valid @RequestBody GatewayDTO gatewayDTO) {
        GatewayDTO created = gatewayService.createGateway(gatewayDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GatewayDTO> updateGateway(@PathVariable Long id,
                                                    @Valid @RequestBody GatewayDTO gatewayDTO) {
        GatewayDTO updated = gatewayService.updateGateway(id, gatewayDTO);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<GatewayDTO> patchGateway(@PathVariable Long id,
                                                   @Valid @RequestBody GatewayPatchDTO gatewayPatchDTO) {
        GatewayDTO patched = gatewayService.patchGateway(id, gatewayPatchDTO);
        return ResponseEntity.ok(patched);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGateway(@PathVariable Long id) {
        gatewayService.deleteGateway(id);
        return ResponseEntity.noContent().build();
    }
}
