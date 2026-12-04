package web.gestaoemprestimos.emprestimo;

import java.security.Principal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
import web.gestaoemprestimos.emprestimo.dto.EmprestimoFiltro;
import web.gestaoemprestimos.emprestimo.dto.EmprestimoRequest;
import web.gestaoemprestimos.emprestimo.dto.SituacaoEmprestimo;
import web.gestaoemprestimos.equipamento.EquipamentoService;

@Slf4j
@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private static final String LISTA = "emprestimos/lista";
    private static final String FORMULARIO = "emprestimos/form";
    private static final String DETALHES = "emprestimos/detalhes";

    private final EmprestimoService emprestimoService;
    private final EquipamentoService equipamentoService;

    public EmprestimoController(EmprestimoService emprestimoService, EquipamentoService equipamentoService) {
        this.emprestimoService = emprestimoService;
        this.equipamentoService = equipamentoService;
    }

    @GetMapping
    public String pesquisar(EmprestimoFiltro emprestimoFiltro, Model model,
                            @PageableDefault(size = 6)
                            @SortDefault(sort = "dataEmprestimo", direction = Sort.Direction.DESC) Pageable pageable,
                            HttpServletRequest request, HtmxRequest htmxRequest) {
        Page<Emprestimo> pagina = emprestimoService.pesquisar(emprestimoFiltro, pageable);
        model.addAttribute("pagina", new PageWrapper<>(pagina, request));
        model.addAttribute("resumo", emprestimoService.resumo());
        model.addAttribute("situacoes", SituacaoEmprestimo.values());
        return htmxRequest.isHtmxRequest() ? LISTA + " :: conteudo" : LISTA;
    }

    @GetMapping("/novo")
    public String abrirCadastro(Model model, HtmxRequest htmxRequest) {
        model.addAttribute("emprestimoRequest", emprestimoService.novoFormulario());
        prepararFormulario(model);
        return htmxRequest.isHtmxRequest() ? FORMULARIO + " :: formulario" : FORMULARIO;
    }

    @PostMapping
    public String cadastrar(@Valid EmprestimoRequest emprestimoRequest, BindingResult resultado, Model model,
                            Principal usuarioLogado, RedirectAttributes redirect, HtmxRequest htmxRequest) {
        emprestimoService.validarRegras(emprestimoRequest, resultado);
        if (!resultado.hasErrors()) {
            try {
                Emprestimo emprestimo = emprestimoService.registrar(emprestimoRequest, usuarioLogado.getName());
                redirect.addFlashAttribute(Notificacao.ATRIBUTO,
                        Notificacao.sucesso("Empréstimo nº " + emprestimo.getId() + " registrado com sucesso!"));
                return htmxRequest.isHtmxRequest()
                        ? "redirect:htmx:location:/emprestimos/" + emprestimo.getId()
                        : "redirect:/emprestimos/" + emprestimo.getId();
            } catch (RegraNegocioException e) {
                resultado.reject("regraNegocio", e.getMessage());
            }
        }
        log.info("Empréstimo inválido: {}", resultado.getAllErrors());
        prepararFormulario(model);
        return htmxRequest.isHtmxRequest() ? FORMULARIO + " :: formulario" : FORMULARIO;
    }

    @GetMapping("/{id}")
    public String detalhar(@PathVariable("id") Long id, Model model, HtmxRequest htmxRequest) {
        model.addAttribute("emprestimo", emprestimoService.buscarPorId(id));
        return htmxRequest.isHtmxRequest() ? DETALHES + " :: conteudo" : DETALHES;
    }

    @PostMapping("/{id}/devolucao")
    public String devolver(@PathVariable("id") Long id, RedirectAttributes redirect, HtmxRequest htmxRequest) {
        try {
            emprestimoService.registrarDevolucao(id);
            redirect.addFlashAttribute(Notificacao.ATRIBUTO,
                    Notificacao.sucesso("Devolução do empréstimo nº " + id + " registrada. Equipamentos disponíveis novamente."));
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute(Notificacao.ATRIBUTO, Notificacao.aviso(e.getMessage()));
        }
        return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/emprestimos" : "redirect:/emprestimos";
    }

    private void prepararFormulario(Model model) {
        model.addAttribute("equipamentosDisponiveis", equipamentoService.listarDisponiveis());
        model.addAttribute("maximoEquipamentos", EmprestimoRequest.MAXIMO_EQUIPAMENTOS);
        model.addAttribute("prazoMaximo", EmprestimoService.PRAZO_MAXIMO_DIAS);
    }
}
