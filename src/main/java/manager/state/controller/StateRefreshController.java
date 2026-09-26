package manager.state.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import manager.state.service.GatewayRefreshService;

@RestController
@RequestMapping("/state")
@AllArgsConstructor
public class StateRefreshController {

    private final GatewayRefreshService gatewayRefreshService;

    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(@RequestParam(defaultValue = "false") boolean force) {
        gatewayRefreshService.requestRefresh(force);
        return ResponseEntity.accepted().build();
    }
}
