package web.gestaoemprestimos.categoria;

import org.springframework.stereotype.Component;

import web.gestaoemprestimos.categoria.dto.CategoriaRequest;
import web.gestaoemprestimos.core.validation.VerificadorValorUnico;

/** Garante que nao existam duas categorias com o mesmo nome (ignorando maiusculas). */
@Component
public class NomeCategoriaUnicoVerificador implements VerificadorValorUnico {

    private final CategoriaRepository categoriaRepository;

    public NomeCategoriaUnicoVerificador(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public boolean isUnico(Object valor, Object objetoRaiz) {
        String nome = valor.toString().trim();
        Long id = (objetoRaiz instanceof CategoriaRequest request) ? request.getId() : null;
        if (id == null) {
            return !categoriaRepository.existsByNomeIgnoreCase(nome);
        }
        return !categoriaRepository.existsByNomeIgnoreCaseAndIdNot(nome, id);
    }
}
