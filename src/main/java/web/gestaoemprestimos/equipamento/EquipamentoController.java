package web.gestaoemprestimos.equipamento;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import web.gestaoemprestimos.categoria.CategoriaService;
import web.gestaoemprestimos.common.enums.StatusEquipamento;
import web.gestaoemprestimos.common.exception.RegraNegocioException;
import web.gestaoemprestimos.core.web.notificacao.Notificacao;
import web.gestaoemprestimos.core.web.pagination.PageWrapper;
import web.gestaoemprestimos.equipamento.dto.EquipamentoFiltro;
import web.gestaoemprestimos.equipamento.dto.EquipamentoRequest;

@Slf4j
@Controller
@RequestMapping("/equipamentos")
public class EquipamentoController {

    private static final String LISTA = "equipamentos/lista";
    private static final String FORMULARIO = "equipamentos/form";

    private final EquipamentoService equipamentoService;
    private final CategoriaService categoriaService;

    public EquipamentoController(EquipamentoService equipamentoService, CategoriaService categoriaService) {
        this.equipamentoService = equipamentoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String pesquisar(EquipamentoFiltro equipamentoFiltro, Model model,
                            @PageableDefault(size = 8)
                            @SortDefault(sort = "patrimonio", direction = Sort.Direction.ASC) Pageable pageable,
                            HttpServletRequest request, HtmxRequest htmxRequest) {
        Page<Equipamento> pagina = equipamentoService.pesquisar(equipamentoFiltro, pageable);
        model.addAttribute("pagina", new PageWrapper<>(pagina, request));
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("situacoes", StatusEquipamento.values());
        return htmxRequest.isHtmxRequest() ? LISTA + " :: conteudo" : LISTA;
    }

    @GetMapping("/novo")
    public String abrirCadastro(EquipamentoRequest equipamentoRequest, Model model, HtmxRequest htmxRequest) {
        prepararFormulario(model, null);
        return view(htmxRequest);
    }

    @PostMapping
    public String cadastrar(@Valid EquipamentoRequest equipamentoRequest, BindingResult resultado, Model model,
                            RedirectAttributes redirect, HtmxRequest htmxRequest) {
        if (resultado.hasErrors()) {
            log.info("Equipamento inválido: {}", resultado.getAllErrors());
            prepararFormulario(model, null);
            return view(htmxRequest);
        }
        equipamentoService.salvar(equipamentoRequest);
        redirect.addFlashAttribute(Notificacao.ATRIBUTO, Notificacao.sucesso("Equipamento cadastrado com sucesso!"));
        return redirecionarParaLista(htmxRequest);
    }

    @GetMapping("/{id}/editar")
    public String abrirEdicao(@PathVariable("id") Long id, Model model, HtmxRequest htmxRequest) {
        EquipamentoRequest equipamentoRequest = equipamentoService.buscarParaEdicao(id);
        model.addAttribute("equipamentoRequest", equipamentoRequest);
        prepararFormulario(model, id);
        return view(htmxRequest);
    }

    @PutMapping("/{id}")
    public String editar(@PathVariable("id") Long id, @Valid EquipamentoRequest equipamentoRequest,
                         BindingResult resultado, Model model, RedirectAttributes redirect, HtmxRequest htmxRequest) {
        equipamentoRequest.setId(id);
        if (!resultado.hasErrors()) {
            try {
                equipamentoService.atualizar(id, equipamentoRequest);
                redirect.addFlashAttribute(Notificacao.ATRIBUTO, Notificacao.sucesso("Equipamento alterado com sucesso!"));
                return redirecionarParaLista(htmxRequest);
            } catch (RegraNegocioException e) {
                resultado.rejectValue("status", "regraNegocio", e.getMessage());
            }
        }
        log.info("Equipamento inválido na edição: {}", resultado.getAllErrors());
        prepararFormulario(model, id);
        return view(htmxRequest);
    }

    @DeleteMapping("/{id}")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes redirect, HtmxRequest htmxRequest) {
        try {
            equipamentoService.excluir(id);
            redirect.addFlashAttribute(Notificacao.ATRIBUTO, Notificacao.sucesso("Equipamento excluído com sucesso!"));
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute(Notificacao.ATRIBUTO, Notificacao.erro(e.getMessage()));
        }
        return redirecionarParaLista(htmxRequest);
    }

    /** Listas usadas pelo formulario e situacao atual do equipamento (na edicao). */
    private void prepararFormulario(Model model, Long id) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("situacoesEditaveis", new StatusEquipamento[] {
                StatusEquipamento.DISPONIVEL, StatusEquipamento.MANUTENCAO, StatusEquipamento.INATIVO });
        boolean emprestado = id != null
                && equipamentoService.buscarPorId(id).getStatus() == StatusEquipamento.EMPRESTADO;
        model.addAttribute("emprestado", emprestado);
    }

    private static String view(HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? FORMULARIO + " :: formulario" : FORMULARIO;
    }

    private static String redirecionarParaLista(HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/equipamentos" : "redirect:/equipamentos";
    }
}
