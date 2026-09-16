package manager.device.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import manager.device.refresh.DeviceStateRefreshService;

@RestController
@RequestMapping("/state")
@AllArgsConstructor
public class StateRefreshController {

    private final DeviceStateRefreshService deviceStateRefreshService;

    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(@RequestParam(defaultValue = "false") boolean force) {
        deviceStateRefreshService.requestRefresh(force);
        return ResponseEntity.accepted().build();
    }
}
