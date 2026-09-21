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

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import manager.gateway.model.dto.GatewayDTO;
import manager.gateway.model.dto.GatewayPatchDTO;
import manager.gateway.model.dto.GatewayWriteDTO;
import manager.gateway.service.GatewayService;

@RestController
@RequestMapping("/gateways")
@AllArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;


    @GetMapping
    public ResponseEntity<List<GatewayDTO>> getAllGateways() {
        return ResponseEntity.ok(gatewayService.findAll());
    }


    @GetMapping("/{id}")
    public ResponseEntity<GatewayDTO> getGatewayById(@PathVariable UUID id) {
        return ResponseEntity.ok(gatewayService.getById(id));
    }


    @PostMapping
    public ResponseEntity<GatewayDTO> createGateway(@Valid @RequestBody GatewayWriteDTO gatewayWriteDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(gatewayService.create(gatewayWriteDTO));
    }


    @PutMapping("/{id}")
    public ResponseEntity<GatewayDTO> updateGateway(@PathVariable UUID id,
                                                    @Valid @RequestBody GatewayWriteDTO gatewayWriteDTO) {
        return ResponseEntity.ok(gatewayService.updateById(id, gatewayWriteDTO));
    }


    @PatchMapping("/{id}")
    public ResponseEntity<GatewayDTO> patchGateway(@PathVariable UUID id,
                                                   @Valid @RequestBody GatewayPatchDTO gatewayPatchDTO) {
        return ResponseEntity.ok(gatewayService.partialUpdateById(id, gatewayPatchDTO));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGateway(@PathVariable UUID id) {
        gatewayService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
