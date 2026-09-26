package manager.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    /**
     * SPA deep links under {@code /home}. Excludes {@code /home/assets/**} and paths with a file
     * extension so Vite-built static files keep being served by the resource handler.
     */
    @GetMapping({
        "/home",
        "/home/",
        "/home/{segment:^(?!assets$)[^\\.]+}",
        "/home/{segment:^(?!assets$)[^\\.]+}/{*rest}"
    })
    public String spa() {
        return "forward:/home/index.html";
    }
}
