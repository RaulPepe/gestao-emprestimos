package web.gestaoemprestimos.categoria;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.gestaoemprestimos.categoria.dto.CategoriaFiltro;
import web.gestaoemprestimos.categoria.dto.CategoriaRequest;
import web.gestaoemprestimos.common.exception.EntidadeNaoEncontradaException;
import web.gestaoemprestimos.common.exception.RegraNegocioException;
import web.gestaoemprestimos.equipamento.EquipamentoRepository;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final EquipamentoRepository equipamentoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, EquipamentoRepository equipamentoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.equipamentoRepository = equipamentoRepository;
    }

    public Page<Categoria> pesquisar(CategoriaFiltro filtro, Pageable pageable) {
        String nome = filtro.getNome();
        if (nome == null || nome.isBlank()) {
            return categoriaRepository.findAll(pageable);
        }
        return categoriaRepository.findByNomeContainingIgnoreCase(nome.trim(), pageable);
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAllByOrderByNomeAsc();
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Categoria não encontrada"));
    }

    public CategoriaRequest buscarParaEdicao(Long id) {
        Categoria categoria = buscarPorId(id);
        CategoriaRequest request = new CategoriaRequest();
        request.setId(categoria.getId());
        request.setNome(categoria.getNome());
        request.setDescricao(categoria.getDescricao());
        return request;
    }

    @Transactional
    public Categoria salvar(CategoriaRequest request) {
        Categoria categoria = new Categoria();
        preencher(categoria, request);
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria atualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarPorId(id);
        preencher(categoria, request);
        return categoriaRepository.save(categoria);
    }

    /**
     * Regra: uma categoria so pode ser excluida se nenhum equipamento estiver
     * vinculado a ela.
     */
    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarPorId(id);
        long quantidade = equipamentoRepository.countByCategoriaId(id);
        if (quantidade > 0) {
            throw new RegraNegocioException("A categoria \"" + categoria.getNome() + "\" possui "
                    + quantidade + (quantidade == 1 ? " equipamento vinculado" : " equipamentos vinculados")
                    + " e não pode ser excluída.");
        }
        categoriaRepository.delete(categoria);
    }

    private void preencher(Categoria categoria, CategoriaRequest request) {
        categoria.setNome(request.getNome().trim());
        String descricao = request.getDescricao();
        categoria.setDescricao(descricao == null || descricao.isBlank() ? null : descricao.trim());
    }
}
