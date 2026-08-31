package manager.device.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import manager.device.service.DeviceStateSyncService;

@RestController
@RequestMapping("/state")
@AllArgsConstructor
public class StateRefreshController {

    private final DeviceStateSyncService deviceStateSyncService;

    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(@RequestParam(defaultValue = "false") boolean force) {
        deviceStateSyncService.refreshAll(force);
        return ResponseEntity.noContent().build();
    }
}
