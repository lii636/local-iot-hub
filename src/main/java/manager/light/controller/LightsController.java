package manager.light.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import manager.light.service.LightsService;

@RestController("/lights")
@AllArgsConstructor
public class LightsController {
    private LightsService lightsService;

    // TODO should also resolve id
    @GetMapping("/{name}")
    public void lightAction(@PathVariable String name, @RequestParam(required = false) GenericAction action){
        lightsService.lightAction(name,action);
    }
}
