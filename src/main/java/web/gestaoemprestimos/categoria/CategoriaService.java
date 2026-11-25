package web.gestaoemprestimos.categoria;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.gestaoemprestimos.categoria.dto.CategoriaRequest;
import web.gestaoemprestimos.common.exception.EntidadeNaoEncontradaException;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public Page<Categoria> buscarTodos(String nomeBusca, Pageable pageable) {
        if (nomeBusca != null && !nomeBusca.isBlank()) {
            return categoriaRepository.findByNomeContainingIgnoreCase(nomeBusca, pageable);
        }
        return categoriaRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Categoria não encontrada."));
    }

    @Transactional
    public Categoria salvar(CategoriaRequest dto) {
        Categoria categoria = new Categoria();
        categoria.setNome(dto.getNome());
        categoria.setDescricao(dto.getDescricao());
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria atualizar(Long id, CategoriaRequest dto) {
        Categoria categoria = buscarPorId(id);
        categoria.setNome(dto.getNome());
        categoria.setDescricao(dto.getDescricao());
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public void excluir(Long id) {
        Categoria categoria = buscarPorId(id);
        categoriaRepository.delete(categoria);
    }
}