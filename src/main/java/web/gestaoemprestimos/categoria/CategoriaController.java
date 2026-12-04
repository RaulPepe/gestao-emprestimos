package web.gestaoemprestimos.categoria;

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
import web.gestaoemprestimos.categoria.dto.CategoriaFiltro;
import web.gestaoemprestimos.categoria.dto.CategoriaRequest;
import web.gestaoemprestimos.common.exception.RegraNegocioException;
import web.gestaoemprestimos.core.web.notificacao.Notificacao;
import web.gestaoemprestimos.core.web.pagination.PageWrapper;

@Slf4j
@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private static final String LISTA = "categorias/lista";
    private static final String FORMULARIO = "categorias/form";

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String pesquisar(CategoriaFiltro categoriaFiltro, Model model,
                            @PageableDefault(size = 8)
                            @SortDefault(sort = "nome", direction = Sort.Direction.ASC) Pageable pageable,
                            HttpServletRequest request, HtmxRequest htmxRequest) {
        Page<Categoria> pagina = categoriaService.pesquisar(categoriaFiltro, pageable);
        model.addAttribute("pagina", new PageWrapper<>(pagina, request));
        return htmxRequest.isHtmxRequest() ? LISTA + " :: conteudo" : LISTA;
    }

    @GetMapping("/nova")
    public String abrirCadastro(CategoriaRequest categoriaRequest, HtmxRequest htmxRequest) {
        return view(FORMULARIO, htmxRequest);
    }

    @PostMapping
    public String cadastrar(@Valid CategoriaRequest categoriaRequest, BindingResult resultado,
                            RedirectAttributes redirect, HtmxRequest htmxRequest) {
        if (resultado.hasErrors()) {
            log.info("Categoria inválida: {}", resultado.getAllErrors());
            return view(FORMULARIO, htmxRequest);
        }
        categoriaService.salvar(categoriaRequest);
        redirect.addFlashAttribute(Notificacao.ATRIBUTO, Notificacao.sucesso("Categoria cadastrada com sucesso!"));
        return redirecionarParaLista(htmxRequest);
    }

    @GetMapping("/{id}/editar")
    public String abrirEdicao(@PathVariable("id") Long id, Model model, HtmxRequest htmxRequest) {
        model.addAttribute("categoriaRequest", categoriaService.buscarParaEdicao(id));
        return view(FORMULARIO, htmxRequest);
    }

    @PutMapping("/{id}")
    public String editar(@PathVariable("id") Long id, @Valid CategoriaRequest categoriaRequest, BindingResult resultado,
                         RedirectAttributes redirect, HtmxRequest htmxRequest) {
        categoriaRequest.setId(id);
        if (resultado.hasErrors()) {
            log.info("Categoria inválida na edição: {}", resultado.getAllErrors());
            return view(FORMULARIO, htmxRequest);
        }
        categoriaService.atualizar(id, categoriaRequest);
        redirect.addFlashAttribute(Notificacao.ATRIBUTO, Notificacao.sucesso("Categoria alterada com sucesso!"));
        return redirecionarParaLista(htmxRequest);
    }

    @DeleteMapping("/{id}")
    public String excluir(@PathVariable("id") Long id, RedirectAttributes redirect, HtmxRequest htmxRequest) {
        try {
            categoriaService.excluir(id);
            redirect.addFlashAttribute(Notificacao.ATRIBUTO, Notificacao.sucesso("Categoria excluída com sucesso!"));
        } catch (RegraNegocioException e) {
            redirect.addFlashAttribute(Notificacao.ATRIBUTO, Notificacao.erro(e.getMessage()));
        }
        return redirecionarParaLista(htmxRequest);
    }

    private static String view(String nome, HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? nome + " :: formulario" : nome;
    }

    private static String redirecionarParaLista(HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/categorias" : "redirect:/categorias";
    }
}
