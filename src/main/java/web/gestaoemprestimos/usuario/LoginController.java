package web.gestaoemprestimos.usuario;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import web.gestaoemprestimos.core.web.notificacao.Notificacao;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login(HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "login :: formulario" : "login";
    }

    /** Chamado pelo Spring Security (forward) quando o e-mail ou a senha nao conferem. */
    @PostMapping("/login-error")
    public String loginError(String username, Model model, HtmxRequest htmxRequest) {
        model.addAttribute("username", username);
        model.addAttribute("erroLogin", "E-mail e/ou senha inválidos.");
        model.addAttribute(Notificacao.ATRIBUTO, Notificacao.erro("E-mail e/ou senha inválidos."));
        return htmxRequest.isHtmxRequest() ? "login :: formulario" : "login";
    }
}
