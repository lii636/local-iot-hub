package manager.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping({"/home", "/home/", "/home/admin", "/home/admin/"})
    public String spa() {
        return "forward:/home/index.html";
    }
}
