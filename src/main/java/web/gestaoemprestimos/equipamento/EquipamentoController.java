package web.gestaoemprestimos.equipamento;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import web.gestaoemprestimos.categoria.CategoriaRepository;
import web.gestaoemprestimos.common.enums.StatusEquipamento;

@Controller
@RequestMapping("/equipamentos")
public class EquipamentoController {

    private final EquipamentoRepository equipamentoRepository;
    private final CategoriaRepository categoriaRepository;

    public EquipamentoController(EquipamentoRepository equipamentoRepository, CategoriaRepository categoriaRepository) {
        this.equipamentoRepository = equipamentoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("equipamentos", equipamentoRepository.findAll());
        return "equipamentos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        Equipamento equipamento = new Equipamento();
        equipamento.setStatus(StatusEquipamento.DISPONIVEL);
        model.addAttribute("equipamento", equipamento);
        model.addAttribute("categorias", categoriaRepository.findAll());
        return "equipamentos/create";
    }

    @PostMapping("/salvar")
    public String salvar(Equipamento equipamento) {
        if (equipamento.getId() == null) {
            equipamento.setStatus(StatusEquipamento.DISPONIVEL);
        }
        equipamentoRepository.save(equipamento);
        return "redirect:/equipamentos";
    }

    @GetMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        equipamentoRepository.deleteById(id);
        return "redirect:/equipamentos";
    }
}