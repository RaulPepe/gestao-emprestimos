package web.gestaoemprestimos.usuario;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/novo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "usuarios/novo";
    }

    @PostMapping("/salvar")
    public String salvar(Usuario usuario, @RequestParam(defaultValue = "ROLE_ALUNO") String papelNome) {
        usuarioService.registrarUsuario(usuario, papelNome);
        return "redirect:/";
    }
}
