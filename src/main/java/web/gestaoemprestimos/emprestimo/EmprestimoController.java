package web.gestaoemprestimos.emprestimo;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import web.gestaoemprestimos.usuario.UsuarioRepository;
import web.gestaoemprestimos.equipamento.Equipamento;
import web.gestaoemprestimos.equipamento.EquipamentoRepository;
import web.gestaoemprestimos.common.enums.StatusEmprestimo;
import web.gestaoemprestimos.common.enums.StatusEquipamento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoRepository emprestimoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EquipamentoRepository equipamentoRepository;

    public EmprestimoController(EmprestimoRepository emprestimoRepository,
                                UsuarioRepository usuarioRepository,
                                EquipamentoRepository equipamentoRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.usuarioRepository = usuarioRepository;
        this.equipamentoRepository = equipamentoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("emprestimos", emprestimoRepository.findAll());
        return "emprestimos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setDataEmprestimo(LocalDate.now());

        model.addAttribute("emprestimo", emprestimo);
        model.addAttribute("equipamentos", equipamentoRepository.findByStatus(StatusEquipamento.DISPONIVEL));

        return "emprestimos/create";
    }

    @PostMapping("/salvar")
    @Transactional
    public String salvar(Emprestimo emprestimo,
                         @RequestParam(name = "equipamentoIds", required = false) List<Long> equipamentoIds,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {

        if (equipamentoIds == null || equipamentoIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("erro", "Selecione pelo menos um equipamento disponível para realizar o empréstimo.");
            return "redirect:/emprestimos/novo";
        }

        // Registra automaticamente o funcionário/admin logado como responsável pela liberação
        if (authentication != null) {
            usuarioRepository.findByUsername(authentication.getName())
                    .ifPresent(emprestimo::setUsuario);
        }

        emprestimo.setStatus(StatusEmprestimo.EMPRESTADO);
        emprestimo.setDataSolicitacao(LocalDateTime.now());

        List<Equipamento> selecionados = equipamentoRepository.findAllById(equipamentoIds);
        for (Equipamento eq : selecionados) {
            if (eq.getStatus() != StatusEquipamento.DISPONIVEL) {
                redirectAttributes.addFlashAttribute("erro", "O equipamento '" + eq.getDescricao() + "' não está mais disponível.");
                return "redirect:/emprestimos/novo";
            }

            eq.setStatus(StatusEquipamento.EMPRESTADO);
            equipamentoRepository.save(eq);

            ItemEmprestimo item = new ItemEmprestimo();
            item.setEquipamento(eq);
            emprestimo.adicionarItem(item);
        }

        emprestimoRepository.save(emprestimo);
        return "redirect:/emprestimos";
    }

    @PostMapping("/{id}/devolver")
    @Transactional
    public String devolver(@PathVariable Long id) {
        emprestimoRepository.findById(id).ifPresent(emp -> {
            if (emp.getStatus() == StatusEmprestimo.EMPRESTADO) {
                emp.setStatus(StatusEmprestimo.DEVOLVIDO);
                emp.setDataDevolucao(LocalDateTime.now());

                if (emp.getItens() != null) {
                    for (ItemEmprestimo item : emp.getItens()) {
                        Equipamento eq = item.getEquipamento();
                        if (eq != null) {
                            eq.setStatus(StatusEquipamento.DISPONIVEL);
                            equipamentoRepository.save(eq);
                        }
                    }
                }

                emprestimoRepository.save(emp);
            }
        });
        return "redirect:/emprestimos";
    }
}