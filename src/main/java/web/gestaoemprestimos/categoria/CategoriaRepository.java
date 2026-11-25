package web.gestaoemprestimos.categoria;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    
    boolean existsByNomeIgnoreCase(String nome);
    
    // Método adicionado para a busca com paginação no Controller
    Page<Categoria> findByNomeContainingIgnoreCase(String nome, Pageable pageable);
}