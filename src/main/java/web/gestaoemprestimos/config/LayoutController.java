package web.gestaoemprestimos.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/layout")
public class LayoutController {

    @GetMapping("/navbar")
    public String navbar() {
        return "layout/layoutpadrao :: navbar";
    }
}
