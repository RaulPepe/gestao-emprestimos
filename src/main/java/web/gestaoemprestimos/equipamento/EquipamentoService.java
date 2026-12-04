package web.gestaoemprestimos.equipamento;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.gestaoemprestimos.categoria.Categoria;
import web.gestaoemprestimos.categoria.CategoriaService;
import web.gestaoemprestimos.common.enums.StatusEquipamento;
import web.gestaoemprestimos.common.exception.EntidadeNaoEncontradaException;
import web.gestaoemprestimos.common.exception.RegraNegocioException;
import web.gestaoemprestimos.emprestimo.ItemEmprestimoRepository;
import web.gestaoemprestimos.equipamento.dto.EquipamentoFiltro;
import web.gestaoemprestimos.equipamento.dto.EquipamentoRequest;

@Service
@Transactional(readOnly = true)
public class EquipamentoService {

    private final EquipamentoRepository equipamentoRepository;
    private final ItemEmprestimoRepository itemEmprestimoRepository;
    private final CategoriaService categoriaService;

    public EquipamentoService(EquipamentoRepository equipamentoRepository,
                              ItemEmprestimoRepository itemEmprestimoRepository,
                              CategoriaService categoriaService) {
        this.equipamentoRepository = equipamentoRepository;
        this.itemEmprestimoRepository = itemEmprestimoRepository;
        this.categoriaService = categoriaService;
    }

    public Page<Equipamento> pesquisar(EquipamentoFiltro filtro, Pageable pageable) {
        return equipamentoRepository.findAll(EquipamentoSpecs.filtrar(filtro), pageable);
    }

    public List<Equipamento> listarDisponiveis() {
        return equipamentoRepository.findByStatusOrderByCategoriaNomeAscDescricaoAsc(StatusEquipamento.DISPONIVEL);
    }

    public Equipamento buscarPorId(Long id) {
        return equipamentoRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Equipamento não encontrado"));
    }

    public EquipamentoRequest buscarParaEdicao(Long id) {
        Equipamento equipamento = buscarPorId(id);
        EquipamentoRequest request = new EquipamentoRequest();
        request.setId(equipamento.getId());
        request.setPatrimonio(equipamento.getPatrimonio());
        request.setDescricao(equipamento.getDescricao());
        request.setCategoriaId(equipamento.getCategoria().getId());
        request.setStatus(equipamento.getStatus());
        return request;
    }

    /** Regra: todo equipamento novo entra no sistema como DISPONIVEL. */
    @Transactional
    public Equipamento salvar(EquipamentoRequest request) {
        Equipamento equipamento = new Equipamento();
        preencher(equipamento, request);
        equipamento.setStatus(StatusEquipamento.DISPONIVEL);
        return equipamentoRepository.save(equipamento);
    }

    /**
     * Regras da edicao:
     * <ul>
     * <li>um equipamento EMPRESTADO so muda de situacao pela devolucao do emprestimo;</li>
     * <li>a situacao EMPRESTADO nao pode ser escolhida manualmente;</li>
     * <li>as demais situacoes (disponivel, manutencao, inativo) podem ser trocadas livremente.</li>
     * </ul>
     */
    @Transactional
    public Equipamento atualizar(Long id, EquipamentoRequest request) {
        Equipamento equipamento = buscarPorId(id);
        StatusEquipamento atual = equipamento.getStatus();
        StatusEquipamento novo = request.getStatus() != null ? request.getStatus() : atual;

        if (atual == StatusEquipamento.EMPRESTADO && novo != StatusEquipamento.EMPRESTADO) {
            throw new RegraNegocioException("Este equipamento está emprestado. Registre a devolução do empréstimo "
                    + "antes de alterar a situação.");
        }
        if (atual != StatusEquipamento.EMPRESTADO && novo == StatusEquipamento.EMPRESTADO) {
            throw new RegraNegocioException("A situação \"Emprestado\" é definida automaticamente ao registrar um empréstimo.");
        }

        preencher(equipamento, request);
        equipamento.setStatus(novo);
        return equipamentoRepository.save(equipamento);
    }

    /**
     * Regra: equipamentos que ja participaram de algum emprestimo nao sao apagados
     * (o historico e o relatorio dependem deles). Nesse caso o equipamento deve
     * ser marcado como INATIVO.
     */
    @Transactional
    public void excluir(Long id) {
        Equipamento equipamento = buscarPorId(id);
        if (equipamento.getStatus() == StatusEquipamento.EMPRESTADO) {
            throw new RegraNegocioException("O equipamento " + equipamento.getPatrimonio()
                    + " está emprestado e não pode ser excluído.");
        }
        if (itemEmprestimoRepository.existsByEquipamentoId(id)) {
            throw new RegraNegocioException("O equipamento " + equipamento.getPatrimonio()
                    + " possui histórico de empréstimos. Para retirá-lo de uso, altere a situação para Inativo.");
        }
        equipamentoRepository.delete(equipamento);
    }

    private void preencher(Equipamento equipamento, EquipamentoRequest request) {
        Categoria categoria = categoriaService.buscarPorId(request.getCategoriaId());
        equipamento.setPatrimonio(request.getPatrimonio().trim().toUpperCase());
        equipamento.setDescricao(request.getDescricao().trim());
        equipamento.setCategoria(categoria);
    }
}
