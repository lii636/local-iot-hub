package manager.light.controller;


import lombok.AllArgsConstructor;
import manager.light.controller.query.actions.Action;
import manager.light.service.LightsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController("/lights")
@AllArgsConstructor
public class LightsController {
    private LightsService lightsService;

    @GetMapping("/{name}")
    public void lightAction(@PathVariable String name, @RequestParam(required = false) Action action){
        lightsService.lightAction(name,action);
    }
}
