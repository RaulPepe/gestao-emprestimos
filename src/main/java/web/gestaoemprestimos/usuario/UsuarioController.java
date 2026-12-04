package web.gestaoemprestimos.usuario;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import web.gestaoemprestimos.common.exception.RegraNegocioException;
import web.gestaoemprestimos.core.web.notificacao.Notificacao;
import web.gestaoemprestimos.core.web.pagination.PageWrapper;
import web.gestaoemprestimos.usuario.dto.UsuarioRequest;

/** Cadastro de usuarios do sistema (somente ADMIN, conforme o SecurityConfig). */
@Slf4j
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private static final String LISTA = "usuarios/lista";
    private static final String FORMULARIO = "usuarios/form";

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model,
                         @PageableDefault(size = 8) @SortDefault(sort = "nome", direction = Sort.Direction.ASC) Pageable pageable,
                         HttpServletRequest request, HtmxRequest htmxRequest) {
        Page<Usuario> pagina = usuarioService.listar(pageable);
        model.addAttribute("pagina", new PageWrapper<>(pagina, request));
        return htmxRequest.isHtmxRequest() ? LISTA + " :: conteudo" : LISTA;
    }

    @GetMapping("/novo")
    public String abrirCadastro(UsuarioRequest usuarioRequest, Model model, HtmxRequest htmxRequest) {
        model.addAttribute("papeis", usuarioService.listarPapeisPermitidos());
        return htmxRequest.isHtmxRequest() ? FORMULARIO + " :: formulario" : FORMULARIO;
    }

    @PostMapping
    public String cadastrar(@Valid UsuarioRequest usuarioRequest, BindingResult resultado, Model model,
                            RedirectAttributes redirect, HtmxRequest htmxRequest) {
        if (!resultado.hasErrors()) {
            try {
                usuarioService.salvar(usuarioRequest);
                redirect.addFlashAttribute(Notificacao.ATRIBUTO,
                        Notificacao.sucesso("Usuário " + usuarioRequest.getEmail().trim().toLowerCase() + " cadastrado com sucesso!"));
                return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/usuarios" : "redirect:/usuarios";
            } catch (RegraNegocioException e) {
                resultado.rejectValue("papelId", "papel.invalido", e.getMessage());
            }
        }
        log.info("Usuário inválido: {}", resultado.getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage()).toList());
        model.addAttribute("papeis", usuarioService.listarPapeisPermitidos());
        return htmxRequest.isHtmxRequest() ? FORMULARIO + " :: formulario" : FORMULARIO;
    }
}
