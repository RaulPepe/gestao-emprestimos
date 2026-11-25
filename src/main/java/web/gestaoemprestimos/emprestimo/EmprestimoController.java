package web.gestaoemprestimos.emprestimo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import web.gestaoemprestimos.usuario.UsuarioRepository;
import web.gestaoemprestimos.equipamento.EquipamentoRepository;
import web.gestaoemprestimos.common.enums.StatusEmprestimo;

import java.time.LocalDate;
import java.time.LocalDateTime;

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
        // Define a data de hoje como padrão para a saída
        emprestimo.setDataEmprestimo(LocalDate.now()); 
        
        model.addAttribute("emprestimo", emprestimo);
        model.addAttribute("usuarios", usuarioRepository.findAll());
        model.addAttribute("equipamentos", equipamentoRepository.findAll());
        
        return "emprestimos/create";
    }

@PostMapping("/salvar")
    public String salvar(Emprestimo emprestimo) {
        emprestimo.setStatus(StatusEmprestimo.EMPRESTADO);
        emprestimo.setDataSolicitacao(LocalDateTime.now()); 
        emprestimoRepository.save(emprestimo);
        return "redirect:/emprestimos";
    }
}