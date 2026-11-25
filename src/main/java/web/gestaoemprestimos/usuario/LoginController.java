package web.gestaoemprestimos.usuario;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "login :: formulario" : "login";
    }

    @PostMapping("/login-error")
    public String loginError(String username, Model model) {
        model.addAttribute("username", username);
        model.addAttribute("erroLogin", "E-mail e/ou senha inválidos.");
        return "login :: formulario";
    }
}
